package com.fairoptima.entity;

import jakarta.persistence.*;

/** Şirketin resmi bilgileri. Tek başına var olmaz; yaşam döngüsü Company'ye bağlıdır. */
@Entity
@Table(name = "company_profiles")
public class CompanyProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "tax_number", nullable = false, unique = true, length = 10)
    private String taxNumber;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "address", nullable = false, length = 300)
    private String address;

    @Column(name = "employee_count", nullable = false)
    private Integer employeeCount;

    public CompanyProfile() {}

    public Long getId() { return id; }

    public String getTaxNumber() { return taxNumber; }
    public void setTaxNumber(String taxNumber) { this.taxNumber = taxNumber; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Integer getEmployeeCount() { return employeeCount; }
    public void setEmployeeCount(Integer employeeCount) { this.employeeCount = employeeCount; }
}
