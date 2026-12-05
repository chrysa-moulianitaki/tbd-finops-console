package gr.ihu.finops.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

@Embeddable
public class MonthKey implements Serializable {
    @Column(name = "billing_month") private LocalDate billingMonth;
    @Column(name = "ref_id") private Integer refId;

    public MonthKey() { }
    public LocalDate getBillingMonth() { return billingMonth; }
    public Integer getRefId() { return refId; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MonthKey k)) return false;
        return Objects.equals(billingMonth, k.billingMonth) && Objects.equals(refId, k.refId);
    }
    @Override public int hashCode() { return Objects.hash(billingMonth, refId); }
}
