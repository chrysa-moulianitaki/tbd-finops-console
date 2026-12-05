package gr.ihu.finops.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

@Embeddable
public class CostLineItemId implements Serializable {
    @Column(name = "line_id") private Long lineId;
    @Column(name = "billing_period_start") private LocalDate billingPeriodStart;

    public CostLineItemId() { }
    public Long getLineId() { return lineId; }
    public LocalDate getBillingPeriodStart() { return billingPeriodStart; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CostLineItemId other)) return false;
        return Objects.equals(lineId, other.lineId) && Objects.equals(billingPeriodStart, other.billingPeriodStart);
    }
    @Override public int hashCode() { return Objects.hash(lineId, billingPeriodStart); }
}
