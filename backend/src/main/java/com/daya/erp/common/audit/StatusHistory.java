package com.daya.erp.common.audit;

import javax.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "status_history")
public class StatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String entityName;
    private Long entityId;
    private String oldStatus;
    private String newStatus;
    private String changedBy;
    private String notes;
    private Instant changedAt = Instant.now();

    public StatusHistory() {}
    public StatusHistory(String entityName, Long entityId, String oldStatus, String newStatus, String changedBy, String notes) {
        this.entityName = entityName;
        this.entityId = entityId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public String getEntityName() { return entityName; }
    public Long getEntityId() { return entityId; }
    public String getOldStatus() { return oldStatus; }
    public String getNewStatus() { return newStatus; }
    public String getChangedBy() { return changedBy; }
    public String getNotes() { return notes; }
    public Instant getChangedAt() { return changedAt; }
}
// common update on 2023-04-12
// common update on 2023-10-19
// common update on 2024-01-11
// common update on 2024-05-16
// common update on 2024-05-17
// common update on 2023-12-15
// common update on 2024-03-14
// common update on 2024-04-01
