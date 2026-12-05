package gr.ihu.finops;

import gr.ihu.finops.db.HibernateUtil;
import gr.ihu.finops.db.Tx;
import gr.ihu.finops.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class SmokeTest {
    static final String USER = "SmokeTest";

    public static void main(String[] args) {
        try {

            String v = Tx.run(USER, s -> s.createNativeQuery("select version()", String.class).getSingleResult());
            ok(1, "σύνδεση: " + v.substring(0, Math.min(v.length(), 40)));

            Tx.exec(USER, s -> {
                for (Class<?> c : List.of(Provider.class, BillingAccount.class, SubAccount.class, Service.class,
                        Team.class, Budget.class, AnalysisRun.class, Recommendation.class, CostLineItem.class, AuditLog.class)) {
                    Long n = s.createQuery("select count(*) from " + c.getSimpleName(), Long.class).getSingleResult();
                    System.out.printf("     %-16s %,d%n", c.getSimpleName(), n);
                }
            });
            ok(2, "HQL σε όλα τα entities");

            List<ServiceMonthCost> top = Tx.run(USER, s -> s.createQuery(
                    "from ServiceMonthCost m where m.id.billingMonth = :m order by m.effectiveCost desc",
                    ServiceMonthCost.class).setParameter("m", LocalDate.of(2024, 9, 1)).setMaxResults(5).getResultList());
            top.forEach(m -> System.out.printf("     %-45s %10.2f%n", m.getServiceName(), m.getEffectiveCost()));
            ok(3, "materialized view (top-5 υπηρεσίες)");

            List<Object[]> rows = Tx.run(USER, s -> s.createQuery(
                    "select t.name, count(sa) from Team t left join t.subAccounts sa group by t.name order by t.name",
                    Object[].class).getResultList());
            rows.forEach(r -> System.out.printf("     %-10s %s λογαριασμοί%n", r[0], r[1]));
            ok(4, "@OneToMany / join");

            Integer teamId = Tx.run(USER, s -> {
                Team t = new Team("SmokeTeam", "CC-999", "smoke@example.com");
                s.persist(t);
                return t.getId();
            });
            ok(5, "persist νέας ομάδας, id = " + teamId);

            Tx.exec(USER, s -> s.createNativeMutationQuery("CALL sp_set_budget(:t, :m, :a)")
                    .setParameter("t", teamId).setParameter("m", LocalDate.of(2024, 9, 1))
                    .setParameter("a", new BigDecimal("123.45")).executeUpdate());
            BigDecimal cost = Tx.run(USER, s -> s.createNativeQuery(
                    "select fn_team_month_cost(1, cast(:m as date))", BigDecimal.class)
                    .setParameter("m", LocalDate.of(2024, 9, 1)).getSingleResult());
            ok(6, "CALL sp_set_budget + fn_team_month_cost(Platform) = " + cost);

            List<AuditLog> log = Tx.run(USER, s -> s.createQuery(
                    "from AuditLog order by id desc", AuditLog.class).setMaxResults(3).getResultList());
            log.forEach(a -> System.out.printf("     %-12s %s %-6s κλειδί %s%n", a.getAppUser(), a.getOperation(), a.getTableName(), a.getRowPk()));
            ok(7, "audit_log γράφτηκε από trigger");

            Tx.exec(USER, s -> s.remove(s.get(Team.class, teamId)));
            ok(8, "remove ομάδας SmokeTeam");

            System.out.println("\nΟΛΑ ΚΑΛΑ. Η Java μιλά με τη βάση μέσω Hibernate.");
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static void ok(int n, String what) { System.out.println("OK " + n + "  " + what); }
}
