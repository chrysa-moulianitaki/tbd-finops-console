package gr.ihu.finops.db;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class Queries {
    private Queries() { }

    public record Result(String[] columns, List<Object[]> rows) { }

    public static Result topServices(LocalDate month, int n) {
        return new Result(new String[]{"Υπηρεσία", "Κατηγορία", "Κόστος (USD)", "Γραμμές"},
                Tx.run("system", s -> s.createQuery(
                        "select m.serviceName, m.serviceCategory, m.effectiveCost, m.lineCount "
                      + "from ServiceMonthCost m where m.id.billingMonth = :m order by m.effectiveCost desc",
                        Object[].class).setParameter("m", month).setMaxResults(n).getResultList()));
    }

    public static Result budgetVsActual(LocalDate month) {
        return new Result(new String[]{"Ομάδα", "Budget", "Πραγματικό", "Διαφορά"},
                Tx.run("system", s -> s.createQuery(
                        "select t.name, b.amount, c.effectiveCost, c.effectiveCost - b.amount "
                      + "from Budget b join b.team t "
                      + "join TeamMonthCost c on c.id.refId = t.id and c.id.billingMonth = b.billingMonth "
                      + "where b.billingMonth = :m order by c.effectiveCost - b.amount desc",
                        Object[].class).setParameter("m", month).getResultList()));
    }

    public static Result expensiveResources(LocalDate month, BigDecimal min, String region) {
        return new Result(new String[]{"Πόρος", "Υπηρεσία", "Region", "Κόστος (USD)"},
                Tx.run("system", s -> {
                    StringBuilder hql = new StringBuilder(
                            "select c.resourceId, c.service.name, c.regionId, sum(c.effectiveCost) "
                          + "from CostLineItem c where c.id.billingPeriodStart = :m and c.resourceId is not null");
                    if (region != null) hql.append(" and c.regionId = :r");
                    hql.append(" group by c.resourceId, c.service.name, c.regionId "
                             + "having sum(c.effectiveCost) > :min order by sum(c.effectiveCost) desc");
                    var q = s.createQuery(hql.toString(), Object[].class)
                             .setParameter("m", month).setParameter("min", min);
                    if (region != null) q.setParameter("r", region);
                    return q.getResultList();
                }));
    }

    public static Result dailyCostByProvider(LocalDate month, String provider) {
        return new Result(new String[]{"Ημέρα", "Κόστος (USD)", "Γραμμές"},
                Tx.run("system", s -> s.createQuery(
                        "select day(c.chargePeriodStart), sum(c.effectiveCost), count(c) "
                      + "from CostLineItem c join c.service sv join sv.provider p "
                      + "where c.id.billingPeriodStart = :m and p.name = :p "
                      + "group by day(c.chargePeriodStart) order by 1",
                        Object[].class).setParameter("m", month).setParameter("p", provider).getResultList()));
    }

    public static Result recommendationsBy(List<String> statuses, BigDecimal minSavings) {
        return new Result(new String[]{"#", "Τύπος", "Λογαριασμός", "Εξοικονόμηση", "Κατάσταση", "Ανέλαβε"},
                Tx.run("system", s -> s.createQuery(
                        "select r.id, r.type, r.subAccount.name, r.estMonthlySavings, r.status, r.claimedBy "
                      + "from Recommendation r where r.status in :st and r.estMonthlySavings >= :min "
                      + "order by r.estMonthlySavings desc",
                        Object[].class).setParameterList("st", statuses).setParameter("min", minSavings)
                        .getResultList()));
    }

    public static Result costByTag(String key, LocalDate month) {
        return new Result(new String[]{"Τιμή tag", "Κόστος (USD)"},
                Tx.run("system", s -> rows(s.createNativeQuery(
                        "select tag_value, effective_cost from fn_cost_by_tag(:k, :m)")
                        .setParameter("k", key).setParameter("m", month).getResultList())));
    }

    @SuppressWarnings("unchecked")
    private static List<Object[]> rows(List<?> list) {
        return (List<Object[]>) list;
    }

    public static List<String> regions() {
        return Tx.run("system", s -> s.createQuery(
                "select distinct c.regionId from CostLineItem c where c.regionId is not null order by 1",
                String.class).getResultList());
    }

    public static List<String> providers() {
        return Tx.run("system", s -> s.createQuery("select p.name from Provider p order by p.name", String.class)
                .getResultList());
    }
}
