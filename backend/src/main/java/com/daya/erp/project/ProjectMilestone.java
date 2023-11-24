package com.daya.erp.project;

import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.*;

@Entity
@Table(name = "project_milestones")
public class ProjectMilestone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private OrderProject project;

    private Integer sequenceNo;
    private String milestoneName;
    private String ownerRole;
    private String status = "PENDING"; // PENDING, IN_PROGRESS, COMPLETED, DELAYED

    public ProjectMilestone() {}
    public ProjectMilestone(OrderProject project, Integer sequenceNo, String milestoneName, String ownerRole, String status) {
        this.project = project;
        this.sequenceNo = sequenceNo;
        this.milestoneName = milestoneName;
        this.ownerRole = ownerRole;
        this.status = status;
    }

    public Long getId() { return id; }
    public Integer getSequenceNo() { return sequenceNo; }
    public String getMilestoneName() { return milestoneName; }
    public String getOwnerRole() { return ownerRole; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
// project update on 2024-01-25
// project update on 2024-04-09
