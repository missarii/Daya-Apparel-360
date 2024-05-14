package com.daya.erp.purchasing;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "purchase_requisitions")
public class PurchaseRequisition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String reqNumber;
    private Long salesOrderId;
    private Long itemId;
    private BigDecimal requiredQty;
    private BigDecimal availableQtySnapshot;
    private BigDecimal shortageQty;
    private String status = "OPEN";
    private Instant createdAt = Instant.now();

    public PurchaseRequisition() {}
    public PurchaseRequisition(String reqNumber, Long salesOrderId, Long itemId, BigDecimal requiredQty,
                               BigDecimal availableQtySnapshot, BigDecimal shortageQty) {
        this.reqNumber = reqNumber;
        this.salesOrderId = salesOrderId;
        this.itemId = itemId;
        this.requiredQty = requiredQty;
        this.availableQtySnapshot = availableQtySnapshot;
        this.shortageQty = shortageQty;
    }

    public Long getId() { return id; }
    public String getReqNumber() { return reqNumber; }
    public Long getSalesOrderId() { return salesOrderId; }
    public Long getItemId() { return itemId; }
    public BigDecimal getRequiredQty() { return requiredQty; }
    public BigDecimal getAvailableQtySnapshot() { return availableQtySnapshot; }
    public BigDecimal getShortageQty() { return shortageQty; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
// purchasing update on 2023-10-03
// purchasing update on 2024-07-05
// purchasing update on 2024-07-10
// purchasing update on 2023-04-04
// purchasing update on 2023-07-09
// purchasing update on 2024-05-14
