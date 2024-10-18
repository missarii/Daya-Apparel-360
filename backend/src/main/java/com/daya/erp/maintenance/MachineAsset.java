package com.daya.erp.maintenance;

import javax.persistence.*;

@Entity
@Table(name = "assets")
public class MachineAsset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String assetCode;
    private String assetName;
    private String productionLine;
    private Integer pmIntervalHours = 500;
    private Integer currentOperatingHours = 0;
    private Integer lastPmHours = 0;
    private String status = "OPERATIONAL"; // OPERATIONAL, PM_DUE, UNDER_MAINTENANCE

    public MachineAsset() {}
    public MachineAsset(String assetCode, String assetName, String productionLine, Integer pmIntervalHours, Integer currentOperatingHours, Integer lastPmHours) {
        this.assetCode = assetCode;
        this.assetName = assetName;
        this.productionLine = productionLine;
        this.pmIntervalHours = pmIntervalHours;
        this.currentOperatingHours = currentOperatingHours;
        this.lastPmHours = lastPmHours;
    }

    public Long getId() { return id; }
    public String getAssetCode() { return assetCode; }
    public String getAssetName() { return assetName; }
    public String getProductionLine() { return productionLine; }
    public Integer getPmIntervalHours() { return pmIntervalHours; }
    public Integer getCurrentOperatingHours() { return currentOperatingHours; }
    public void setCurrentOperatingHours(Integer currentOperatingHours) { this.currentOperatingHours = currentOperatingHours; }
    public Integer getLastPmHours() { return lastPmHours; }
    public void setLastPmHours(Integer lastPmHours) { this.lastPmHours = lastPmHours; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Transient
    public Integer getNextPmHours() {
        return lastPmHours + pmIntervalHours;
    }
}
// maintenance update on 2024-01-22
// maintenance update on 2024-07-12
// maintenance update on 2024-06-22
// maintenance update on 2024-10-18
