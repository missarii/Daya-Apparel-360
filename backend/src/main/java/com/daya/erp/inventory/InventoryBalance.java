package com.daya.erp.inventory;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "inventory_balances")
public class InventoryBalance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long warehouseId;
    private Long itemId;
    private BigDecimal onHandQty = BigDecimal.ZERO;
    private BigDecimal reservedQty = BigDecimal.ZERO;
    private BigDecimal avgUnitCost = BigDecimal.ZERO;

    public InventoryBalance() {}
    public InventoryBalance(Long warehouseId, Long itemId, BigDecimal onHandQty, BigDecimal reservedQty, BigDecimal avgUnitCost) {
        this.warehouseId = warehouseId;
        this.itemId = itemId;
        this.onHandQty = onHandQty;
        this.reservedQty = reservedQty;
        this.avgUnitCost = avgUnitCost;
    }

    public Long getId() { return id; }
    public Long getWarehouseId() { return warehouseId; }
    public Long getItemId() { return itemId; }
    public BigDecimal getOnHandQty() { return onHandQty; }
    public void setOnHandQty(BigDecimal onHandQty) { this.onHandQty = onHandQty; }
    public BigDecimal getReservedQty() { return reservedQty; }
    public void setReservedQty(BigDecimal reservedQty) { this.reservedQty = reservedQty; }
    public BigDecimal getAvgUnitCost() { return avgUnitCost; }
    public void setAvgUnitCost(BigDecimal avgUnitCost) { this.avgUnitCost = avgUnitCost; }

    @Transient
    public BigDecimal getAvailableQty() {
        return onHandQty.subtract(reservedQty);
    }
}
// inventory update on 2023-09-06
// inventory update on 2024-03-25
// inventory update on 2023-09-20
// inventory update on 2023-10-03
// inventory update on 2023-10-09
// inventory update on 2023-12-21
// inventory update on 2024-04-02
// inventory update on 2024-09-11
