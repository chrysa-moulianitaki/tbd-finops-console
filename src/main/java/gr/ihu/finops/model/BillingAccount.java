package gr.ihu.finops.model;

import jakarta.persistence.*;

@Entity @Table(name = "billing_account")
public class BillingAccount {
    @Id @Column(name = "billing_account_id", length = 100) private String id;
    @Column(name = "billing_account_name", length = 200) private String name;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "provider_id") private Provider provider;

    public String getId() { return id; }
    public String getName() { return name; }
    public Provider getProvider() { return provider; }
    @Override public String toString() { return name; }
}
