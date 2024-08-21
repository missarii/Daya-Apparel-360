package com.daya.erp.organization;

import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.*;

@Entity
@Table(name = "erp_users")
public class ErpUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String username;
    @Column(nullable = false)
    private String fullName;
    @Column(nullable = false)
    private String email;
    @JsonIgnore
    @Column(nullable = false)
    private String passwordHash;
    @Column(nullable = false)
    private String roleCode;
    private String departmentCode;
    private boolean active = true;

    public ErpUser() {}
    public ErpUser(String username, String fullName, String email, String passwordHash, String roleCode, String departmentCode) {
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.roleCode = roleCode;
        this.departmentCode = departmentCode;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRoleCode() { return roleCode; }
    public void setRoleCode(String roleCode) { this.roleCode = roleCode; }
    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
// organization update on 2023-03-15
// organization update on 2023-03-24
// organization update on 2023-09-17
// organization update on 2023-11-15
// organization update on 2024-01-23
// organization update on 2024-04-06
// organization update on 2024-07-31
// organization update on 2024-08-21
