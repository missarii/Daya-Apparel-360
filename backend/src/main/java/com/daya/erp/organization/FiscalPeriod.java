package com.daya.erp.organization;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "fiscal_periods")
public class FiscalPeriod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long companyId;
    @Column(unique = true, nullable = false)
    private String periodCode;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status = "OPEN";

    public FiscalPeriod() {}
    public FiscalPeriod(Long companyId, String periodCode, LocalDate startDate, LocalDate endDate, String status) {
        this.companyId = companyId;
        this.periodCode = periodCode;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    public Long getId() { return id; }
    public Long getCompanyId() { return companyId; }
    public String getPeriodCode() { return periodCode; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
// organization update on 2023-09-15
// organization update on 2024-08-02
// organization update on 2023-02-14
// organization update on 2023-08-31
// organization update on 2023-11-20
// organization update on 2024-02-14
// organization update on 2024-03-15
// organization update on 2024-08-01
