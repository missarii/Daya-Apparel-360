package com.daya.erp.sales;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sales_orders")
public class SalesOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String orderNumber;
    @Column(nullable = false)
    private Long customerId;
    private String customerPoNumber;
    private LocalDate orderDate;
    private LocalDate requiredDeliveryDate;
    private String currencyCode = "USD";
    private String status = "DRAFT";
    private BigDecimal totalAmount = BigDecimal.ZERO;
    private String cancellationReason;

    @OneToMany(mappedBy = "salesOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<SalesOrderLine> lines = new ArrayList<SalesOrderLine>();

    public Long getId() { return id; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getCustomerPoNumber() { return customerPoNumber; }
    public void setCustomerPoNumber(String customerPoNumber) { this.customerPoNumber = customerPoNumber; }
    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }
    public LocalDate getRequiredDeliveryDate() { return requiredDeliveryDate; }
    public void setRequiredDeliveryDate(LocalDate requiredDeliveryDate) { this.requiredDeliveryDate = requiredDeliveryDate; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getCancellationReason() { return cancellationReason; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
    public List<SalesOrderLine> getLines() { return lines; }
}
// sales update on 2023-01-07
// sales update on 2023-11-16
// sales update on 2023-11-20
// sales update on 2024-03-18
// sales update on 2024-09-19
// sales update on 2023-04-21
// sales update on 2023-04-25
// sales update on 2023-06-09
// sales update on 2023-10-17
// sales update on 2023-11-14
// sales update on 2024-05-14
// sales update on 2024-07-18
// sales update on 2024-07-25
// sales update on 2024-10-14
