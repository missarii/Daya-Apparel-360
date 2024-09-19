package com.daya.erp.inventory;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "stock_reservations")
public class StockReservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long salesOrderId;
    private Long itemId;
    private Long warehouseId;
    private BigDecimal reservedQty;
    private String status = "ACTIVE";

    public StockReservation() {}
    public StockReservation(Long salesOrderId, Long itemId, Long warehouseId, BigDecimal reservedQty, String status) {
        this.salesOrderId = salesOrderId;
        this.itemId = itemId;
        this.warehouseId = warehouseId;
        this.reservedQty = reservedQty;
        this.status = status;
    }

    public Long getId() { return id; }
    public Long getSalesOrderId() { return salesOrderId; }
    public Long getItemId() { return itemId; }
    public Long getWarehouseId() { return warehouseId; }
    public BigDecimal getReservedQty() { return reservedQty; }
    public void setReservedQty(BigDecimal reservedQty) { this.reservedQty = reservedQty; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
// inventory update on 2023-07-26
// inventory update on 2024-01-22
// inventory update on 2024-06-26
// inventory update on 2024-08-12
// inventory update on 2023-10-23
// inventory update on 2024-08-18
// inventory update on 2024-09-19
