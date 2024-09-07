package com.daya.erp.maintenance;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "maintenance_orders")
public class MaintenanceOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String workOrderNumber;
    private Long assetId;
    private String orderType; // PREVENTIVE, BREAKDOWN
    private String description;
    private BigDecimal downtimeHours = BigDecimal.ZERO;
    private BigDecimal sparePartsCost = BigDecimal.ZERO;
    private BigDecimal laborCost = BigDecimal.ZERO;
    private String status = "OPEN"; // OPEN, IN_PROGRESS, COMPLETED
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getWorkOrderNumber() { return workOrderNumber; }
    public void setWorkOrderNumber(String workOrderNumber) { this.workOrderNumber = workOrderNumber; }
    public Long getAssetId() { return assetId; }
    public void setAssetId(Long assetId) { this.assetId = assetId; }
    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getDowntimeHours() { return downtimeHours; }
    public void setDowntimeHours(BigDecimal downtimeHours) { this.downtimeHours = downtimeHours; }
    public BigDecimal getSparePartsCost() { return sparePartsCost; }
    public void setSparePartsCost(BigDecimal sparePartsCost) { this.sparePartsCost = sparePartsCost; }
    public BigDecimal getLaborCost() { return laborCost; }
    public void setLaborCost(BigDecimal laborCost) { this.laborCost = laborCost; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
// maintenance update on 2024-03-25
// maintenance update on 2024-05-09
// maintenance update on 2024-06-29
// maintenance update on 2024-09-07
