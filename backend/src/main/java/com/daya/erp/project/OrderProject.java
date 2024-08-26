package com.daya.erp.project;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects")
public class OrderProject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String projectCode;
    private String projectName;
    private Long salesOrderId;
    private BigDecimal budgetAmount = BigDecimal.ZERO;
    private BigDecimal actualCostAmount = BigDecimal.ZERO;
    private String status = "ACTIVE";

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<ProjectMilestone> milestones = new ArrayList<ProjectMilestone>();

    public Long getId() { return id; }
    public String getProjectCode() { return projectCode; }
    public void setProjectCode(String projectCode) { this.projectCode = projectCode; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public Long getSalesOrderId() { return salesOrderId; }
    public void setSalesOrderId(Long salesOrderId) { this.salesOrderId = salesOrderId; }
    public BigDecimal getBudgetAmount() { return budgetAmount; }
    public void setBudgetAmount(BigDecimal budgetAmount) { this.budgetAmount = budgetAmount; }
    public BigDecimal getActualCostAmount() { return actualCostAmount; }
    public void setActualCostAmount(BigDecimal actualCostAmount) { this.actualCostAmount = actualCostAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<ProjectMilestone> getMilestones() { return milestones; }
}
// project update on 2024-02-02
// project update on 2024-10-04
// project update on 2024-01-18
// project update on 2024-08-26
