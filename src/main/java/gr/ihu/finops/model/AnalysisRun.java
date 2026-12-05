package gr.ihu.finops.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name = "analysis_run")
public class AnalysisRun {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "run_id") private Integer id;
    @Column(name = "started_at", nullable = false) private OffsetDateTime startedAt = OffsetDateTime.now();
    @Column(name = "finished_at") private OffsetDateTime finishedAt;
    @Column(name = "run_name", nullable = false, length = 50) private String name;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "scope_sub_account") private SubAccount scope;
    @Column(name = "status", nullable = false, length = 12) private String status = "running";
    @OneToMany(mappedBy = "run") private List<Recommendation> recommendations = new ArrayList<>();

    public Integer getId() { return id; }
    public OffsetDateTime getStartedAt() { return startedAt; }
    public OffsetDateTime getFinishedAt() { return finishedAt; }
    public void setFinishedAt(OffsetDateTime finishedAt) { this.finishedAt = finishedAt; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public SubAccount getScope() { return scope; }
    public void setScope(SubAccount scope) { this.scope = scope; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<Recommendation> getRecommendations() { return recommendations; }
}
