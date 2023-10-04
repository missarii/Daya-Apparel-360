package com.daya.erp.finance;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String accountCode;
    private String accountName;
    private String accountType; // ASSET, LIABILITY, REVENUE, EXPENSE
    private BigDecimal balance = BigDecimal.ZERO;

    public Account() {}
    public Account(String accountCode, String accountName, String accountType, BigDecimal balance) {
        this.accountCode = accountCode;
        this.accountName = accountName;
        this.accountType = accountType;
        this.balance = balance;
    }

    public Long getId() { return id; }
    public String getAccountCode() { return accountCode; }
    public String getAccountName() { return accountName; }
    public String getAccountType() { return accountType; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
// finance update on 2024-09-18
