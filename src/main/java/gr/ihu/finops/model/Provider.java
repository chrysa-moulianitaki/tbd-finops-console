package gr.ihu.finops.model;

import jakarta.persistence.*;

@Entity @Table(name = "provider")
public class Provider {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "provider_id") private Integer id;
    @Column(name = "provider_name", nullable = false, unique = true, length = 100) private String name;

    public Integer getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    @Override public String toString() { return name; }
}
