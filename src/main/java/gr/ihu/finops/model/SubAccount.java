package gr.ihu.finops.model;

import jakarta.persistence.*;

@Entity @Table(name = "sub_account")
public class SubAccount {
    @Id @Column(name = "sub_account_id", length = 200) private String id;
    @Column(name = "sub_account_name", length = 200) private String name;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "billing_account_id") private BillingAccount billingAccount;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "team_id") private Team team;

    public String getId() { return id; }
    public String getName() { return name; }
    public BillingAccount getBillingAccount() { return billingAccount; }
    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }
    @Override public String toString() { return name; }
}
