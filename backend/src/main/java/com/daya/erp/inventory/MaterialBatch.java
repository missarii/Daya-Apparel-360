package com.daya.erp.inventory;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "material_batches")
public class MaterialBatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String batchNumber;
    private String barcode;
    private Long itemId;
    private Long warehouseId;
    private String binLocation;
    private BigDecimal qtyReceived;
    private BigDecimal qtyRemaining;
    private Instant receivedAt = Instant.now();

    public MaterialBatch() {}
    public MaterialBatch(String batchNumber, String barcode, Long itemId, Long warehouseId, String binLocation, BigDecimal qtyReceived) {
        this.batchNumber = batchNumber;
        this.barcode = barcode;
        this.itemId = itemId;
        this.warehouseId = warehouseId;
        this.binLocation = binLocation;
        this.qtyReceived = qtyReceived;
        this.qtyRemaining = qtyReceived;
    }

    public Long getId() { return id; }
    public String getBatchNumber() { return batchNumber; }
    public String getBarcode() { return barcode; }
    public Long getItemId() { return itemId; }
    public Long getWarehouseId() { return warehouseId; }
    public String getBinLocation() { return binLocation; }
    public BigDecimal getQtyReceived() { return qtyReceived; }
    public BigDecimal getQtyRemaining() { return qtyRemaining; }
    public void setQtyRemaining(BigDecimal qtyRemaining) { this.qtyRemaining = qtyRemaining; }
    public Instant getReceivedAt() { return receivedAt; }
}
// inventory update on 2023-07-05
// inventory update on 2023-08-30
// inventory update on 2023-11-30
// inventory update on 2024-03-25
// inventory update on 2023-07-07
// inventory update on 2023-10-01
// inventory update on 2024-02-22
// inventory update on 2024-04-18
