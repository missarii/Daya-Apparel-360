package com.daya.erp.organization;

import javax.persistence.*;

@Entity
@Table(name = "departments")
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long factoryId;
    @Column(nullable = false)
    private String deptCode;
    @Column(nullable = false)
    private String deptName;

    public Department() {}
    public Department(Long factoryId, String deptCode, String deptName) {
        this.factoryId = factoryId;
        this.deptCode = deptCode;
        this.deptName = deptName;
    }

    public Long getId() { return id; }
    public Long getFactoryId() { return factoryId; }
    public String getDeptCode() { return deptCode; }
    public String getDeptName() { return deptName; }
}
// organization update on 2023-01-06
// organization update on 2023-01-25
// organization update on 2023-01-11
// organization update on 2023-01-13
// organization update on 2023-11-07
// organization update on 2024-04-04
