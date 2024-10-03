package com.daya.erp.support;

import javax.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "support_tickets")
public class SupportTicket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String ticketNumber;
    private String moduleName;
    private String priority = "MEDIUM"; // CRITICAL, HIGH, MEDIUM, LOW
    private String title;
    @Column(length = 1000)
    private String description;
    private String reportedBy;
    private String status = "OPEN"; // OPEN, TRIAGED, IN_PROGRESS, UAT, RESOLVED, CLOSED
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getTicketNumber() { return ticketNumber; }
    public void setTicketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; }
    public String getModuleName() { return moduleName; }
    public void setModuleName(String moduleName) { this.moduleName = moduleName; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getReportedBy() { return reportedBy; }
    public void setReportedBy(String reportedBy) { this.reportedBy = reportedBy; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
// support update on 2024-03-27
// support update on 2024-05-23
// support update on 2024-06-24
// support update on 2024-05-13
// support update on 2024-08-07
// support update on 2024-10-03
// support update on 2024-10-03
