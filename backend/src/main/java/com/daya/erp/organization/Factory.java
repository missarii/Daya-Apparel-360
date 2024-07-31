package com.daya.erp.organization;

import javax.persistence.*;

@Entity
@Table(name = "factories")
public class Factory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long companyId;
    @Column(unique = true, nullable = false)
    private String factoryCode;
    @Column(nullable = false)
    private String factoryName;
    private String locationCity;
    private Integer dailyCapacityPcs = 4500;
    private boolean active = true;

    public Factory() {}
    public Factory(Long companyId, String factoryCode, String factoryName, String locationCity, Integer dailyCapacityPcs) {
        this.companyId = companyId;
        this.factoryCode = factoryCode;
        this.factoryName = factoryName;
        this.locationCity = locationCity;
        this.dailyCapacityPcs = dailyCapacityPcs;
    }

    public Long getId() { return id; }
    public Long getCompanyId() { return companyId; }
    public String getFactoryCode() { return factoryCode; }
    public String getFactoryName() { return factoryName; }
    public String getLocationCity() { return locationCity; }
    public Integer getDailyCapacityPcs() { return dailyCapacityPcs; }
    public boolean isActive() { return active; }
}
// organization update on 2023-02-23
// organization update on 2023-03-21
// organization update on 2023-03-31
// organization update on 2023-09-07
// organization update on 2023-10-05
// organization update on 2024-05-24
// organization update on 2024-06-18
// organization update on 2023-04-21
// organization update on 2024-01-30
// organization update on 2024-07-31
