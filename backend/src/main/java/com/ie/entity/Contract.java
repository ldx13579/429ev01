package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("import_export_contract")
public class Contract extends BaseEntity {
    private String contractNo;
    private String contractName;
    private String contractType;
    private String tradeType;
    private String tradeMode;
    
    private String partyA;
    private String partyAContact;
    private String partyAPhone;
    
    private String partyB;
    private String partyBContact;
    private String partyBPhone;
    
    private LocalDate signDate;
    private LocalDate effectiveDate;
    private LocalDate expiryDate;
    
    private String currency;
    private BigDecimal totalAmount;
    
    private String deliveryTerm;
    private String deliveryPlace;
    private String paymentMethod;
    
    private String status;
    private LocalDateTime submitTime;
    private LocalDateTime approveTime;
    private Long approveBy;
    private String approveRemark;
    
    private Integer version;
    private String remark;
    
    private BigDecimal costAmount;
    private BigDecimal costAmountCny;
    
    private String invoiceStatus;
    private BigDecimal invoicedAmount;
    private BigDecimal invoicedAmountCny;
    private String taxRefundStatus;
    private BigDecimal taxRefundAmount;
}
