package com.daya.erp.sales;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "quotations")
public class Quotation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String quoteNumber;
    private Long customerId;
    private Long productStyleId;
    private Integer quantity;
    private BigDecimal quotedUnitPrice;
    private LocalDate validUntil;
    private String status = "OPEN";

    public Quotation() {}
    public Quotation(String quoteNumber, Long customerId, Long productStyleId, Integer quantity, BigDecimal quotedUnitPrice, LocalDate validUntil) {
        this.quoteNumber = quoteNumber;
        this.customerId = customerId;
        this.productStyleId = productStyleId;
        this.quantity = quantity;
        this.quotedUnitPrice = quotedUnitPrice;
        this.validUntil = validUntil;
    }

    public Long getId() { return id; }
    public String getQuoteNumber() { return quoteNumber; }
    public Long getCustomerId() { return customerId; }
    public Long getProductStyleId() { return productStyleId; }
    public Integer getQuantity() { return quantity; }
    public BigDecimal getQuotedUnitPrice() { return quotedUnitPrice; }
    public LocalDate getValidUntil() { return validUntil; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
// sales update on 2023-04-13
// sales update on 2023-04-16
// sales update on 2023-08-22
// sales update on 2023-12-18
// sales update on 2024-07-28
// sales update on 2024-04-26
// sales update on 2024-06-18
// sales update on 2024-08-21
