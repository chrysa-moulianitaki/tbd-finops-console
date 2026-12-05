package gr.ihu.finops.db;

import gr.ihu.finops.model.Recommendation;
import gr.ihu.finops.model.Team;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class Repo {
    private Repo() { }

    public static List<LocalDate> months() {
        return Tx.run("system", s -> s.createQuery(
                "select distinct m.id.billingMonth from ServiceMonthCost m order by 1", LocalDate.class)
                .getResultList());
    }

    public static List<Object[]> teams() {
        return Tx.run("system", s -> s.createQuery(
                "select t.id, t.name, t.costCenter, t.ownerEmail, size(t.subAccounts) from Team t order by t.name",
                Object[].class).getResultList());
    }

    public static void saveTeam(String user, Integer id, String name, String costCenter, String email) {
        Tx.exec(user, s -> {
            if (id == null) {
                s.persist(new Team(name, costCenter, email));
            } else {
                Team t = s.get(Team.class, id);
                t.setName(name);
                t.setCostCenter(costCenter);
                t.setOwnerEmail(email);
            }
        });
    }

    public static void deleteTeam(String user, int id) {
        Tx.exec(user, s -> s.remove(s.get(Team.class, id)));
    }

    public static List<Object[]> budgets(LocalDate month) {
        return Tx.run("system", s -> s.createQuery(
                "select t.id, t.name, b.amount, c.effectiveCost, b.version from Team t "
              + "left join Budget b on b.team = t and b.billingMonth = :m "
              + "left join TeamMonthCost c on c.id.refId = t.id and c.id.billingMonth = :m "
              + "order by t.name", Object[].class)
              .setParameter("m", month).getResultList());
    }

    public static void setBudget(String user, int teamId, LocalDate month, BigDecimal amount) {
        Tx.exec(user, s -> s.createNativeMutationQuery("CALL sp_set_budget(:t, :m, :a)")
                .setParameter("t", teamId).setParameter("m", month).setParameter("a", amount)
                .executeUpdate());
    }

    public static int deleteBudget(String user, int teamId, LocalDate month) {
        return Tx.run(user, s -> s.createMutationQuery(
                "delete from Budget b where b.team.id = :t and b.billingMonth = :m")
                .setParameter("t", teamId).setParameter("m", month).executeUpdate());
    }

    public static List<Object[]> recommendations() {
        return Tx.run("system", s -> s.createQuery(
                "select r.id, r.run.name, r.type, r.subAccount.name, coalesce(sv.name, '-'), "
              + "r.estMonthlySavings, r.status, coalesce(r.claimedBy, '-'), r.version "
              + "from Recommendation r left join r.service sv order by r.id", Object[].class)
              .getResultList());
    }

    public static List<Object[]> runs() {
        return Tx.run("system", s -> s.createQuery(
                "select r.id, r.name from AnalysisRun r order by r.id", Object[].class).getResultList());
    }

    public static List<Object[]> subAccounts() {
        return Tx.run("system", s -> s.createQuery(
                "select a.id, a.name from SubAccount a order by a.name", Object[].class).getResultList());
    }

    public static boolean claim(String user, int recId) {
        return Tx.run(user, s -> s.createNativeQuery(
                "select sp_claim_recommendation(:id, :u)", Boolean.class)
                .setParameter("id", recId).setParameter("u", user).getSingleResult());
    }

    public static void setStatus(String user, int recId, String status) {
        Tx.exec(user, s -> {
            Recommendation r = s.get(Recommendation.class, recId);
            r.setStatus(status);
            if ("open".equals(status)) {
                r.setClaimedBy(null);
            } else if (r.getClaimedBy() == null) {
                r.setClaimedBy(user);
            }
        });
    }

    public static void addRecommendation(String user, int runId, String subAccountId, String type,
                                         String description, BigDecimal savings) {
        Tx.exec(user, s -> {
            Recommendation r = new Recommendation();
            r.setRun(s.get(gr.ihu.finops.model.AnalysisRun.class, runId));
            r.setSubAccount(s.get(gr.ihu.finops.model.SubAccount.class, subAccountId));
            r.setType(type);
            r.setDescription(description);
            r.setEstMonthlySavings(savings);
            s.persist(r);
        });
    }

    public static void deleteRecommendation(String user, int recId) {
        Tx.exec(user, s -> s.remove(s.get(Recommendation.class, recId)));
    }

    public static List<Object[]> log(String table, String user) {
        return Tx.run("system", s -> {
            StringBuilder hql = new StringBuilder(
                    "select a.id, a.changedAt, coalesce(a.appUser, a.dbUser), a.tableName, a.operation, a.rowPk, "
                  + "a.oldRow, a.newRow from AuditLog a where 1 = 1");
            if (table != null) hql.append(" and a.tableName = :t");
            if (user != null) hql.append(" and a.appUser = :u");
            hql.append(" order by a.id desc");
            var q = s.createQuery(hql.toString(), Object[].class).setMaxResults(500);
            if (table != null) q.setParameter("t", table);
            if (user != null) q.setParameter("u", user);
            return q.getResultList();
        });
    }

    public static List<String> logUsers() {
        return Tx.run("system", s -> new ArrayList<>(s.createQuery(
                "select distinct a.appUser from AuditLog a where a.appUser is not null order by 1", String.class)
                .getResultList()));
    }
}
