package com.daya.erp.organization;

import javax.persistence.*;

@Entity
@Table(name = "companies")
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String companyCode;
    @Column(nullable = false)
    private String companyName;
    private String baseCurrency = "USD";
    private String country = "Sri Lanka";
    private boolean active = true;

    public Company() {}
    public Company(String companyCode, String companyName, String baseCurrency, String country) {
        this.companyCode = companyCode;
        this.companyName = companyName;
        this.baseCurrency = baseCurrency;
        this.country = country;
    }

    public Long getId() { return id; }
    public String getCompanyCode() { return companyCode; }
    public void setCompanyCode(String companyCode) { this.companyCode = companyCode; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getBaseCurrency() { return baseCurrency; }
    public void setBaseCurrency(String baseCurrency) { this.baseCurrency = baseCurrency; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
// organization update on 2023-01-30
// organization update on 2023-04-26
// organization update on 2023-05-10
// organization update on 2023-06-06
// organization update on 2023-10-13
// organization update on 2023-08-28
// organization update on 2023-09-12
// organization update on 2024-02-26
// organization update on 2024-03-11
// organization update on 2024-03-26
// organization update on 2024-10-19
