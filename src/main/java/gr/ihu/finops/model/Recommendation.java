package gr.ihu.finops.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity @Table(name = "recommendation")
public class Recommendation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rec_id") private Integer id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "run_id") private AnalysisRun run;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "sub_account_id") private SubAccount subAccount;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "service_id") private Service service;
    @Column(name = "resource_id", length = 500) private String resourceId;
    @Column(name = "rec_type", nullable = false, length = 20) private String type;
    @Column(name = "description", nullable = false) private String description;
    @Column(name = "est_monthly_savings", nullable = false, precision = 12, scale = 2) private BigDecimal estMonthlySavings;
    @Column(name = "status", nullable = false, length = 12) private String status = "open";
    @Column(name = "claimed_by", length = 60) private String claimedBy;
    @Column(name = "claimed_at") private OffsetDateTime claimedAt;
    @Version @Column(name = "version") private int version;

    public Integer getId() { return id; }
    public AnalysisRun getRun() { return run; }
    public void setRun(AnalysisRun run) { this.run = run; }
    public SubAccount getSubAccount() { return subAccount; }
    public void setSubAccount(SubAccount subAccount) { this.subAccount = subAccount; }
    public Service getService() { return service; }
    public void setService(Service service) { this.service = service; }
    public String getResourceId() { return resourceId; }
    public void setResourceId(String resourceId) { this.resourceId = resourceId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getEstMonthlySavings() { return estMonthlySavings; }
    public void setEstMonthlySavings(BigDecimal v) { this.estMonthlySavings = v; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getClaimedBy() { return claimedBy; }
    public void setClaimedBy(String claimedBy) { this.claimedBy = claimedBy; }
    public OffsetDateTime getClaimedAt() { return claimedAt; }
    public int getVersion() { return version; }
}
