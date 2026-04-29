package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_supplier")
public class CrmSupplier extends BaseEntity {
    private String supplierCode;
    private String supplierName;
    private String supplierType;
    private String country;
    private String province;
    private String city;
    private String address;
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
    private String productionCapacity;
    private String productCategories;
    private String certification;
    private LocalDate firstCooperationDate;
    private LocalDate lastCooperationDate;
    private Integer totalOrders;
    private java.math.BigDecimal totalAmount;
    private String status;
    private String remark;
    private Long ownerId;
    private String ownerName;
}
