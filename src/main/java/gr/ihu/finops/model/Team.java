package gr.ihu.finops.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name = "team")
public class Team {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "team_id") private Integer id;
    @Column(name = "team_name", nullable = false, unique = true, length = 80) private String name;
    @Column(name = "cost_center", nullable = false, length = 20) private String costCenter;
    @Column(name = "owner_email", nullable = false, length = 120) private String ownerEmail;

    @OneToMany(mappedBy = "team") private List<Budget> budgets = new ArrayList<>();
    @OneToMany(mappedBy = "team") private List<SubAccount> subAccounts = new ArrayList<>();

    public Team() { }
    public Team(String name, String costCenter, String ownerEmail) {
        this.name = name; this.costCenter = costCenter; this.ownerEmail = ownerEmail;
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCostCenter() { return costCenter; }
    public void setCostCenter(String costCenter) { this.costCenter = costCenter; }
    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }
    public List<Budget> getBudgets() { return budgets; }
    public List<SubAccount> getSubAccounts() { return subAccounts; }
    @Override public String toString() { return name; }
}
