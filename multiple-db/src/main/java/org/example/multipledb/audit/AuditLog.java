package org.example.multipledb.audit;

import java.time.LocalDateTime;

public class AuditLog {
    private Long id;
    private String action;
    private String tableName;
    private Long recordId;
    private String performedBy;
    private LocalDateTime performedAt;

    public AuditLog() {}

    public AuditLog(String action, String tableName, Long recordId, String performedBy) {
        this.action = action;
        this.tableName = tableName;
        this.recordId = recordId;
        this.performedBy = performedBy;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }
    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }
    public LocalDateTime getPerformedAt() { return performedAt; }
    public void setPerformedAt(LocalDateTime performedAt) { this.performedAt = performedAt; }
}
