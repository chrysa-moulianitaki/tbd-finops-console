package gr.ihu.finops.db;

import gr.ihu.finops.model.Recommendation;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.sql.SQLException;
import java.util.function.Consumer;

public final class ConcurrencyLab {
    private ConcurrencyLab() { }

    public enum Mode {
        NAIVE("Χωρίς προστασία (READ COMMITTED)"),
        PESSIMISTIC("Pessimistic: SELECT ... FOR UPDATE"),
        OPTIMISTIC("Optimistic: @Version"),
        SERIALIZABLE("Isolation level SERIALIZABLE");

        private final String label;
        Mode(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public interface Logger {
        void log(String user, String message);
    }

    public static String reset(int recId) {
        int n = Tx.run("lab", s -> s.createMutationQuery(
                "update Recommendation r set r.status = 'open', r.claimedBy = null "
              + "where r.id = :id and r.status <> 'implemented'")
                .setParameter("id", recId).executeUpdate());
        return n == 1 ? "Η σύσταση " + recId + " είναι ξανά open." : "Η σύσταση " + recId + " είναι implemented και δεν αλλάζει.";
    }

    public static String run(int recId, Mode mode, long thinkMs, Logger logger) throws InterruptedException {
        long maxLogBefore = Tx.run("lab", s -> s.createQuery("select coalesce(max(a.id), 0L) from AuditLog a", Long.class)
                .getSingleResult());
        long t0 = System.currentTimeMillis();
        Thread maria = new Thread(() -> claim(recId, "Maria", mode, 0, thinkMs, t0, logger));
        Thread nikos = new Thread(() -> claim(recId, "Nikos", mode, 500, thinkMs, t0, logger));
        maria.start();
        nikos.start();
        maria.join();
        nikos.join();
        Object[] r = Tx.run("lab", s -> s.createQuery(
                "select r.status, r.claimedBy, r.version from Recommendation r where r.id = :id", Object[].class)
                .setParameter("id", recId).getSingleResult());
        long updates = Tx.run("lab", s -> s.createQuery(
                "select count(a) from AuditLog a where a.tableName = 'recommendation' and a.operation = 'U' "
              + "and a.rowPk = :pk and a.id > :before", Long.class)
                .setParameter("pk", String.valueOf(recId)).setParameter("before", maxLogBefore).getSingleResult());
        return "Στη βάση: status = " + r[0] + ", claimed_by = " + r[1] + ", version = " + r[2]
             + "  |  UPDATE στο audit_log: " + updates;
    }

    private static void claim(int recId, String user, Mode mode, long startDelay, long think, long t0, Logger logger) {
        Consumer<String> log = m -> logger.log(user, String.format("%4.1f s  %s", (System.currentTimeMillis() - t0) / 1000.0, m));
        sleep(startDelay);
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = s.beginTransaction();
            if (mode == Mode.SERIALIZABLE) {
                s.createNativeMutationQuery("SET TRANSACTION ISOLATION LEVEL SERIALIZABLE").executeUpdate();
            }
            s.createNativeQuery("select set_config('app.user', :u, true)", String.class)
             .setParameter("u", user).getSingleResult();
            switch (mode) {
                case NAIVE, SERIALIZABLE -> {
                    String st = s.createQuery("select r.status from Recommendation r where r.id = :id", String.class)
                                 .setParameter("id", recId).getSingleResult();
                    log.accept("διάβασε status = " + st);
                    sleep(think);
                    if (!"open".equals(st)) {
                        log.accept("δεν είναι open, σταματά");
                        tx.rollback();
                        return;
                    }
                    s.createMutationQuery("update Recommendation r set r.status = 'claimed', r.claimedBy = :u where r.id = :id")
                     .setParameter("u", user).setParameter("id", recId).executeUpdate();
                    log.accept("UPDATE → claimed");
                }
                case PESSIMISTIC -> {
                    log.accept("ζητά κλείδωμα της γραμμής");
                    Recommendation r = s.find(Recommendation.class, recId, LockModeType.PESSIMISTIC_WRITE);
                    log.accept("πήρε το κλείδωμα, status = " + r.getStatus());
                    if (!"open".equals(r.getStatus())) {
                        log.accept("την έχει ήδη ο/η " + r.getClaimedBy() + ", σταματά");
                        tx.rollback();
                        return;
                    }
                    sleep(think);
                    r.setStatus("claimed");
                    r.setClaimedBy(user);
                }
                case OPTIMISTIC -> {
                    Recommendation r = s.find(Recommendation.class, recId);
                    log.accept("διάβασε status = " + r.getStatus() + ", version = " + r.getVersion());
                    sleep(think);
                    if (!"open".equals(r.getStatus())) {
                        log.accept("δεν είναι open, σταματά");
                        tx.rollback();
                        return;
                    }
                    r.setStatus("claimed");
                    r.setClaimedBy(user);
                }
            }
            tx.commit();
            log.accept("COMMIT: ΕΠΙΤΥΧΙΑ");
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                try { tx.rollback(); } catch (RuntimeException ignored) { }
            }
            if (mode == Mode.SERIALIZABLE) {
                log.accept("ROLLBACK: " + Ui.rootMessage(e) + (isSerialization(e) ? " (40001)" : ""));
            } else if (isOptimistic(e)) {
                log.accept("ROLLBACK: η γραμμή άλλαξε από άλλον χρήστη (version)");
            } else {
                log.accept("ROLLBACK: " + Ui.rootMessage(e));
            }
        } finally {
            s.close();
        }
    }

    private static boolean isOptimistic(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            String n = t.getClass().getSimpleName();
            if (n.equals("OptimisticLockException") || n.startsWith("StaleObjectState") || n.equals("StaleStateException")) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSerialization(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof SQLException sql && "40001".equals(sql.getSQLState())) return true;
            if (t.getMessage() != null && t.getMessage().contains("could not serialize")) return true;
            if (t.getClass().getSimpleName().equals("LockAcquisitionException")) return true;
        }
        return false;
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
