package gr.ihu.finops.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import java.math.BigDecimal;

@Entity @Immutable @Table(name = "mv_cost_by_service_month")
public class ServiceMonthCost {
    @EmbeddedId
    @AttributeOverride(name = "refId", column = @Column(name = "service_id"))
    private MonthKey id;
    @Column(name = "service_name") private String serviceName;
    @Column(name = "service_category") private String serviceCategory;
    @Column(name = "effective_cost") private BigDecimal effectiveCost;
    @Column(name = "billed_cost") private BigDecimal billedCost;
    @Column(name = "line_count") private Long lineCount;

    public MonthKey getId() { return id; }
    public String getServiceName() { return serviceName; }
    public String getServiceCategory() { return serviceCategory; }
    public BigDecimal getEffectiveCost() { return effectiveCost; }
    public BigDecimal getBilledCost() { return billedCost; }
    public Long getLineCount() { return lineCount; }
}
