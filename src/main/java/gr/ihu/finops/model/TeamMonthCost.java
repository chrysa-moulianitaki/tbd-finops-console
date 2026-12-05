package gr.ihu.finops.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import java.math.BigDecimal;

@Entity @Immutable @Table(name = "mv_cost_by_team_month")
public class TeamMonthCost {
    @EmbeddedId
    @AttributeOverride(name = "refId", column = @Column(name = "team_id"))
    private MonthKey id;
    @Column(name = "team_name") private String teamName;
    @Column(name = "effective_cost") private BigDecimal effectiveCost;

    public MonthKey getId() { return id; }
    public String getTeamName() { return teamName; }
    public BigDecimal getEffectiveCost() { return effectiveCost; }
}
