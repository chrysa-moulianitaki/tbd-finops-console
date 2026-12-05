package gr.ihu.finops.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import java.time.OffsetDateTime;

@Entity @Immutable @Table(name = "audit_log")
public class AuditLog {
    @Id @Column(name = "log_id") private Long id;
    @Column(name = "table_name") private String tableName;
    @Column(name = "operation") private String operation;
    @Column(name = "changed_at") private OffsetDateTime changedAt;
    @Column(name = "db_user") private String dbUser;
    @Column(name = "app_user") private String appUser;
    @Column(name = "row_pk") private String rowPk;
    @Column(name = "old_row", columnDefinition = "jsonb") private String oldRow;
    @Column(name = "new_row", columnDefinition = "jsonb") private String newRow;

    public Long getId() { return id; }
    public String getTableName() { return tableName; }
    public String getOperation() { return operation; }
    public OffsetDateTime getChangedAt() { return changedAt; }
    public String getDbUser() { return dbUser; }
    public String getAppUser() { return appUser; }
    public String getRowPk() { return rowPk; }
    public String getOldRow() { return oldRow; }
    public String getNewRow() { return newRow; }
}
