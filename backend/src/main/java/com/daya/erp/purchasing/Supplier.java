package com.daya.erp.purchasing;

import javax.persistence.*;

@Entity
@Table(name = "suppliers")
public class Supplier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String supplierCode;
    @Column(nullable = false)
    private String supplierName;
    private String country;
    private Integer leadTimeDays = 10;
    private String status = "ACTIVE";

    public Supplier() {}
    public Supplier(String supplierCode, String supplierName, String country, Integer leadTimeDays) {
        this.supplierCode = supplierCode;
        this.supplierName = supplierName;
        this.country = country;
        this.leadTimeDays = leadTimeDays;
    }

    public Long getId() { return id; }
    public String getSupplierCode() { return supplierCode; }
    public String getSupplierName() { return supplierName; }
    public String getCountry() { return country; }
    public Integer getLeadTimeDays() { return leadTimeDays; }
    public String getStatus() { return status; }
}
// purchasing update on 2024-05-09
// purchasing update on 2024-07-16
// purchasing update on 2024-09-11
// purchasing update on 2023-07-11
