package com.daya.erp.inventory;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "stock_movements")
public class StockMovement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long warehouseId;
    private Long itemId;
    private String movementType;
    private BigDecimal quantityDelta;
    private BigDecimal unitCost;
    private String referenceType;
    private String referenceNumber;
    private String notes;
    private String createdBy;
    private Instant createdAt = Instant.now();

    public StockMovement() {}
    public StockMovement(Long warehouseId, Long itemId, String movementType, BigDecimal quantityDelta,
                         BigDecimal unitCost, String referenceType, String referenceNumber, String notes, String createdBy) {
        this.warehouseId = warehouseId;
        this.itemId = itemId;
        this.movementType = movementType;
        this.quantityDelta = quantityDelta;
        this.unitCost = unitCost;
        this.referenceType = referenceType;
        this.referenceNumber = referenceNumber;
        this.notes = notes;
        this.createdBy = createdBy;
    }

    public Long getId() { return id; }
    public Long getWarehouseId() { return warehouseId; }
    public Long getItemId() { return itemId; }
    public String getMovementType() { return movementType; }
    public BigDecimal getQuantityDelta() { return quantityDelta; }
    public BigDecimal getUnitCost() { return unitCost; }
    public String getReferenceType() { return referenceType; }
    public String getReferenceNumber() { return referenceNumber; }
    public String getNotes() { return notes; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
}
// inventory update on 2023-04-28
// inventory update on 2023-08-25
// inventory update on 2023-10-20
// inventory update on 2024-05-27
// inventory update on 2024-07-29
