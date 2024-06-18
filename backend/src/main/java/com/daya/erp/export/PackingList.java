package com.daya.erp.export;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "packing_lists")
public class PackingList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String packingListNumber;
    private Long salesOrderId;
    private Integer totalGarments;
    private Integer cartonCount;
    private BigDecimal grossWeightKg;
    private BigDecimal netWeightKg;
    private BigDecimal volumeCbm;
    private LocalDate packedDate = LocalDate.now();

    public Long getId() { return id; }
    public String getPackingListNumber() { return packingListNumber; }
    public void setPackingListNumber(String packingListNumber) { this.packingListNumber = packingListNumber; }
    public Long getSalesOrderId() { return salesOrderId; }
    public void setSalesOrderId(Long salesOrderId) { this.salesOrderId = salesOrderId; }
    public Integer getTotalGarments() { return totalGarments; }
    public void setTotalGarments(Integer totalGarments) { this.totalGarments = totalGarments; }
    public Integer getCartonCount() { return cartonCount; }
    public void setCartonCount(Integer cartonCount) { this.cartonCount = cartonCount; }
    public BigDecimal getGrossWeightKg() { return grossWeightKg; }
    public void setGrossWeightKg(BigDecimal grossWeightKg) { this.grossWeightKg = grossWeightKg; }
    public BigDecimal getNetWeightKg() { return netWeightKg; }
    public void setNetWeightKg(BigDecimal netWeightKg) { this.netWeightKg = netWeightKg; }
    public BigDecimal getVolumeCbm() { return volumeCbm; }
    public void setVolumeCbm(BigDecimal volumeCbm) { this.volumeCbm = volumeCbm; }
    public LocalDate getPackedDate() { return packedDate; }
}
// export update on 2024-02-09
// export update on 2024-05-29
// export update on 2024-04-18
// export update on 2024-06-18
