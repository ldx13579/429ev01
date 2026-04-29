package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_customer")
public class CrmCustomer extends BaseEntity {
    private String customerCode;
    private String customerName;
    private String customerNameEn;
    private String customerType;
    private String country;
    private String province;
    private String city;
    private String address;
    private String addressEn;
    private String zipCode;
    private String contactPerson;
    private String contactPhone;
    private String contactEmail;
    private String contactFax;
    private String creditLevel;
    private Integer creditDays;
    private java.math.BigDecimal creditLimit;
    private String taxId;
    private String bankName;
    private String bankAccount;
    private String swiftCode;
    private LocalDate firstDealDate;
    private LocalDate lastDealDate;
    private Integer totalOrders;
    private java.math.BigDecimal totalAmount;
    private String status;
    private String remark;
    private Long ownerId;
    private String ownerName;
}
