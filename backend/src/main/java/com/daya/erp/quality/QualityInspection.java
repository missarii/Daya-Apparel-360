package com.daya.erp.quality;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "quality_inspections")
public class QualityInspection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String inspectionNumber;
    private Long salesOrderId;
    private Long productionOrderId;
    private String productionLine;
    private String stage; // INCOMING, FABRIC, CUTTING, SEWING, FINAL
    private String inspectorName;
    private Integer inspectedQty;
    private Integer defectiveQty;
    private BigDecimal defectRatePct;
    private String defectCategory;
    private String result; // PASSED, FAILED
    private String notes;
    private Instant inspectedAt = Instant.now();

    public Long getId() { return id; }
    public String getInspectionNumber() { return inspectionNumber; }
    public void setInspectionNumber(String inspectionNumber) { this.inspectionNumber = inspectionNumber; }
    public Long getSalesOrderId() { return salesOrderId; }
    public void setSalesOrderId(Long salesOrderId) { this.salesOrderId = salesOrderId; }
    public Long getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(Long productionOrderId) { this.productionOrderId = productionOrderId; }
    public String getProductionLine() { return productionLine; }
    public void setProductionLine(String productionLine) { this.productionLine = productionLine; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public String getInspectorName() { return inspectorName; }
    public void setInspectorName(String inspectorName) { this.inspectorName = inspectorName; }
    public Integer getInspectedQty() { return inspectedQty; }
    public void setInspectedQty(Integer inspectedQty) { this.inspectedQty = inspectedQty; }
    public Integer getDefectiveQty() { return defectiveQty; }
    public void setDefectiveQty(Integer defectiveQty) { this.defectiveQty = defectiveQty; }
    public BigDecimal getDefectRatePct() { return defectRatePct; }
    public void setDefectRatePct(BigDecimal defectRatePct) { this.defectRatePct = defectRatePct; }
    public String getDefectCategory() { return defectCategory; }
    public void setDefectCategory(String defectCategory) { this.defectCategory = defectCategory; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Instant getInspectedAt() { return inspectedAt; }
}
// quality update on 2024-02-12
// quality update on 2024-05-23
// quality update on 2024-06-21
// quality update on 2023-08-16
// quality update on 2023-08-31
// quality update on 2024-01-05
