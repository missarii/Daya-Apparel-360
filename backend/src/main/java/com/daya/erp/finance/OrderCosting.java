package com.daya.erp.finance;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_costings")
public class OrderCosting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private Long salesOrderId;
    private String orderNumber;
    private Integer goodProducedQty;
    private BigDecimal fabricCost = BigDecimal.ZERO;
    private BigDecimal accessoriesCost = BigDecimal.ZERO;
    private BigDecimal laborCost = BigDecimal.ZERO;
    private BigDecimal overheadCost = BigDecimal.ZERO;
    private BigDecimal packagingCost = BigDecimal.ZERO;
    private BigDecimal exportCost = BigDecimal.ZERO;
    private BigDecimal totalCost = BigDecimal.ZERO;
    private BigDecimal costPerGarment = BigDecimal.ZERO;
    private BigDecimal salesRevenue = BigDecimal.ZERO;
    private BigDecimal grossProfit = BigDecimal.ZERO;
    private BigDecimal grossMarginPct = BigDecimal.ZERO;

    public Long getId() { return id; }
    public Long getSalesOrderId() { return salesOrderId; }
    public void setSalesOrderId(Long salesOrderId) { this.salesOrderId = salesOrderId; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public Integer getGoodProducedQty() { return goodProducedQty; }
    public void setGoodProducedQty(Integer goodProducedQty) { this.goodProducedQty = goodProducedQty; }
    public BigDecimal getFabricCost() { return fabricCost; }
    public void setFabricCost(BigDecimal fabricCost) { this.fabricCost = fabricCost; }
    public BigDecimal getAccessoriesCost() { return accessoriesCost; }
    public void setAccessoriesCost(BigDecimal accessoriesCost) { this.accessoriesCost = accessoriesCost; }
    public BigDecimal getLaborCost() { return laborCost; }
    public void setLaborCost(BigDecimal laborCost) { this.laborCost = laborCost; }
    public BigDecimal getOverheadCost() { return overheadCost; }
    public void setOverheadCost(BigDecimal overheadCost) { this.overheadCost = overheadCost; }
    public BigDecimal getPackagingCost() { return packagingCost; }
    public void setPackagingCost(BigDecimal packagingCost) { this.packagingCost = packagingCost; }
    public BigDecimal getExportCost() { return exportCost; }
    public void setExportCost(BigDecimal exportCost) { this.exportCost = exportCost; }
    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
    public BigDecimal getCostPerGarment() { return costPerGarment; }
    public void setCostPerGarment(BigDecimal costPerGarment) { this.costPerGarment = costPerGarment; }
    public BigDecimal getSalesRevenue() { return salesRevenue; }
    public void setSalesRevenue(BigDecimal salesRevenue) { this.salesRevenue = salesRevenue; }
    public BigDecimal getGrossProfit() { return grossProfit; }
    public void setGrossProfit(BigDecimal grossProfit) { this.grossProfit = grossProfit; }
    public BigDecimal getGrossMarginPct() { return grossMarginPct; }
    public void setGrossMarginPct(BigDecimal grossMarginPct) { this.grossMarginPct = grossMarginPct; }
}
// finance update on 2024-02-03
// finance update on 2024-04-10
// finance update on 2024-10-21
// finance update on 2024-07-17
