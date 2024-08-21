package com.daya.erp.manufacturing;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "production_orders")
public class ProductionOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String prodOrderNumber;
    private Long salesOrderId;
    private Long productStyleId;
    private String productionLine = "LINE-A1";
    private Integer plannedQty;
    private Integer completedQty = 0;
    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    private String status = "PLANNED";
    private boolean materialOverride = false;

    @OneToMany(mappedBy = "productionOrder", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<ProductionOperation> operations = new ArrayList<ProductionOperation>();

    public Long getId() { return id; }
    public String getProdOrderNumber() { return prodOrderNumber; }
    public void setProdOrderNumber(String prodOrderNumber) { this.prodOrderNumber = prodOrderNumber; }
    public Long getSalesOrderId() { return salesOrderId; }
    public void setSalesOrderId(Long salesOrderId) { this.salesOrderId = salesOrderId; }
    public Long getProductStyleId() { return productStyleId; }
    public void setProductStyleId(Long productStyleId) { this.productStyleId = productStyleId; }
    public String getProductionLine() { return productionLine; }
    public void setProductionLine(String productionLine) { this.productionLine = productionLine; }
    public Integer getPlannedQty() { return plannedQty; }
    public void setPlannedQty(Integer plannedQty) { this.plannedQty = plannedQty; }
    public Integer getCompletedQty() { return completedQty; }
    public void setCompletedQty(Integer completedQty) { this.completedQty = completedQty; }
    public LocalDate getPlannedStartDate() { return plannedStartDate; }
    public void setPlannedStartDate(LocalDate plannedStartDate) { this.plannedStartDate = plannedStartDate; }
    public LocalDate getPlannedEndDate() { return plannedEndDate; }
    public void setPlannedEndDate(LocalDate plannedEndDate) { this.plannedEndDate = plannedEndDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isMaterialOverride() { return materialOverride; }
    public void setMaterialOverride(boolean materialOverride) { this.materialOverride = materialOverride; }
    public List<ProductionOperation> getOperations() { return operations; }
}
// manufacturing update on 2024-06-05
// manufacturing update on 2024-07-30
// manufacturing update on 2023-08-25
// manufacturing update on 2023-10-03
// manufacturing update on 2023-10-19
// manufacturing update on 2023-12-24
// manufacturing update on 2024-08-21
