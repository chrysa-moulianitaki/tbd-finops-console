package gr.ihu.finops.model;

import jakarta.persistence.*;

@Entity @Table(name = "service")
public class Service {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "service_id") private Integer id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "provider_id") private Provider provider;
    @Column(name = "service_name", nullable = false, length = 200) private String name;
    @Column(name = "service_category", length = 50) private String category;

    public Integer getId() { return id; }
    public Provider getProvider() { return provider; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    @Override public String toString() { return name; }
}
