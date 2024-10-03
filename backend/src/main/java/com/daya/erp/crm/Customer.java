package com.daya.erp.crm;

import javax.persistence.*;

@Entity
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String customerCode;
    @Column(nullable = false)
    private String customerName;
    private String country;
    private String currencyCode = "USD";
    private String paymentTerms = "LC 60 Days";
    private String contactName;
    private String contactEmail;
    private String shippingAddress;
    private String status = "ACTIVE";

    public Customer() {}
    public Customer(String customerCode, String customerName, String country, String currencyCode,
                    String paymentTerms, String contactName, String contactEmail, String shippingAddress) {
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.country = country;
        this.currencyCode = currencyCode;
        this.paymentTerms = paymentTerms;
        this.contactName = contactName;
        this.contactEmail = contactEmail;
        this.shippingAddress = shippingAddress;
    }

    public Long getId() { return id; }
    public String getCustomerCode() { return customerCode; }
    public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }
    public String getPaymentTerms() { return paymentTerms; }
    public void setPaymentTerms(String paymentTerms) { this.paymentTerms = paymentTerms; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
// crm update on 2023-03-14
// crm update on 2023-03-30
// crm update on 2023-04-07
// crm update on 2023-06-16
// crm update on 2023-06-30
// crm update on 2023-09-16
// crm update on 2023-10-24
// crm update on 2024-01-12
// crm update on 2023-05-31
// crm update on 2024-02-13
// crm update on 2024-08-16
// crm update on 2024-10-03
