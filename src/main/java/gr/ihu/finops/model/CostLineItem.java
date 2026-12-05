package gr.ihu.finops.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity @Immutable @Table(name = "cost_line_item")
public class CostLineItem {
    @EmbeddedId private CostLineItemId id;
    @Column(name = "charge_period_start") private OffsetDateTime chargePeriodStart;
    @Column(name = "charge_period_end") private OffsetDateTime chargePeriodEnd;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "sub_account_id") private SubAccount subAccount;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "service_id") private Service service;
    @Column(name = "region_id") private String regionId;
    @Column(name = "resource_id") private String resourceId;
    @Column(name = "charge_category") private String chargeCategory;
    @Column(name = "billed_cost") private BigDecimal billedCost;
    @Column(name = "effective_cost") private BigDecimal effectiveCost;
    @Column(name = "list_cost") private BigDecimal listCost;
    @Column(name = "billing_currency") private String billingCurrency;

    public CostLineItemId getId() { return id; }
    public OffsetDateTime getChargePeriodStart() { return chargePeriodStart; }
    public SubAccount getSubAccount() { return subAccount; }
    public Service getService() { return service; }
    public String getRegionId() { return regionId; }
    public String getResourceId() { return resourceId; }
    public String getChargeCategory() { return chargeCategory; }
    public BigDecimal getBilledCost() { return billedCost; }
    public BigDecimal getEffectiveCost() { return effectiveCost; }
    public String getBillingCurrency() { return billingCurrency; }
}
