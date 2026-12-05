package gr.ihu.finops.db;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.function.Function;

public final class Tx {
    private Tx() { }

    public static <T> T run(String appUser, Function<Session, T> work) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                s.createNativeQuery("select set_config('app.user', :u, true)", String.class)
                 .setParameter("u", appUser).getSingleResult();
                T result = work.apply(s);
                tx.commit();
                return result;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    public static void exec(String appUser, java.util.function.Consumer<Session> work) {
        run(appUser, s -> { work.accept(s); return null; });
    }
}
