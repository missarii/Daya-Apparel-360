package com.daya.erp.manufacturing;

import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.*;

@Entity
@Table(name = "production_operations")
public class ProductionOperation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id", nullable = false)
    private ProductionOrder productionOrder;

    private Integer sequenceNo;
    private String operationCode;
    private String operationName;
    private Integer plannedQty;
    private Integer completedQty = 0;
    private Integer rejectedQty = 0;
    private String status = "PENDING";

    public ProductionOperation() {}
    public ProductionOperation(ProductionOrder productionOrder, Integer sequenceNo, String operationCode, String operationName, Integer plannedQty) {
        this.productionOrder = productionOrder;
        this.sequenceNo = sequenceNo;
        this.operationCode = operationCode;
        this.operationName = operationName;
        this.plannedQty = plannedQty;
    }

    public Long getId() { return id; }
    public Integer getSequenceNo() { return sequenceNo; }
    public String getOperationCode() { return operationCode; }
    public String getOperationName() { return operationName; }
    public Integer getPlannedQty() { return plannedQty; }
    public Integer getCompletedQty() { return completedQty; }
    public void setCompletedQty(Integer completedQty) { this.completedQty = completedQty; }
    public Integer getRejectedQty() { return rejectedQty; }
    public void setRejectedQty(Integer rejectedQty) { this.rejectedQty = rejectedQty; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
// manufacturing update on 2024-01-22
// manufacturing update on 2024-03-19
// manufacturing update on 2024-05-23
// manufacturing update on 2024-01-02
// manufacturing update on 2024-09-30
