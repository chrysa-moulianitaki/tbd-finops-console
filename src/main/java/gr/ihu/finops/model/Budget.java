package gr.ihu.finops.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity @Table(name = "budget")
public class Budget {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "budget_id") private Integer id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "team_id") private Team team;
    @Column(name = "billing_month", nullable = false) private LocalDate billingMonth;
    @Column(name = "amount", nullable = false, precision = 14, scale = 2) private BigDecimal amount;
    @Version @Column(name = "version") private int version;

    public Integer getId() { return id; }
    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }
    public LocalDate getBillingMonth() { return billingMonth; }
    public void setBillingMonth(LocalDate billingMonth) { this.billingMonth = billingMonth; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public int getVersion() { return version; }
}
