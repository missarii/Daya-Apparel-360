package com.daya.erp.quality;

import javax.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ncr_records")
public class NcrRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String ncrNumber;
    private Long inspectionId;
    private Long productionOrderId;
    private String productionLine;
    private String severity = "MAJOR";
    @Column(length = 1000)
    private String issueDescription;
    @Column(length = 1000)
    private String rootCause;
    @Column(length = 1000)
    private String correctiveAction;
    @Column(length = 1000)
    private String preventiveAction;
    private String status = "OPEN"; // OPEN, IN_INVESTIGATION, CAPA_IMPLEMENTED, CLOSED
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getNcrNumber() { return ncrNumber; }
    public void setNcrNumber(String ncrNumber) { this.ncrNumber = ncrNumber; }
    public Long getInspectionId() { return inspectionId; }
    public void setInspectionId(Long inspectionId) { this.inspectionId = inspectionId; }
    public Long getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(Long productionOrderId) { this.productionOrderId = productionOrderId; }
    public String getProductionLine() { return productionLine; }
    public void setProductionLine(String productionLine) { this.productionLine = productionLine; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getIssueDescription() { return issueDescription; }
    public void setIssueDescription(String issueDescription) { this.issueDescription = issueDescription; }
    public String getRootCause() { return rootCause; }
    public void setRootCause(String rootCause) { this.rootCause = rootCause; }
    public String getCorrectiveAction() { return correctiveAction; }
    public void setCorrectiveAction(String correctiveAction) { this.correctiveAction = correctiveAction; }
    public String getPreventiveAction() { return preventiveAction; }
    public void setPreventiveAction(String preventiveAction) { this.preventiveAction = preventiveAction; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
// quality update on 2023-07-10
// quality update on 2024-05-30
// quality update on 2024-01-26
// quality update on 2024-09-12
