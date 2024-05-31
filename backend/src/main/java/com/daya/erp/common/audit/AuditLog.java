package com.daya.erp.common.audit;

import javax.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String action;
    private String entityName;
    private Long entityId;
    @Column(length = 1000)
    private String details;
    private Instant createdAt = Instant.now();

    public AuditLog() {}
    public AuditLog(String username, String action, String entityName, Long entityId, String details) {
        this.username = username;
        this.action = action;
        this.entityName = entityName;
        this.entityId = entityId;
        this.details = details;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getAction() { return action; }
    public String getEntityName() { return entityName; }
    public Long getEntityId() { return entityId; }
    public String getDetails() { return details; }
    public Instant getCreatedAt() { return createdAt; }
}
// common update on 2023-03-09
// common update on 2023-05-12
// common update on 2023-05-29
// common update on 2023-09-21
// common update on 2023-11-01
// common update on 2024-09-09
// common update on 2024-09-18
// common update on 2023-01-27
// common update on 2023-03-17
// common update on 2023-05-25
// common update on 2023-07-24
// common update on 2024-05-31
