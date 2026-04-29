package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_payment")
public class FinancePayment extends BaseEntity {
    private String paymentNo;
    private Long contractId;
    private String contractNo;
    private String paymentType;
    private String paymentMethod;
    private String currency;
    private BigDecimal amount;
    private BigDecimal amountCny;
    private BigDecimal exchangeRate;
    private LocalDate paymentDate;
    private String payer;
    private String payee;
    private String bankName;
    private String bankAccount;
    private String swiftCode;
    private String lcNo;
    private LocalDate lcExpiryDate;
    private String lcIssuingBank;
    private String lcAdvisingBank;
    private String collectionNo;
    private String collectionType;
    private String status;
    private String remark;
    private Long verifyBy;
    private LocalDateTime verifyTime;
    private String verifyRemark;
    
    private BigDecimal unverifiedAmount;
    private BigDecimal unverifiedAmountCny;
    private BigDecimal verifiedAmount;
    private BigDecimal verifiedAmountCny;
    private Integer verifyCount;
    
    private BigDecimal invoicedAmount;
    private BigDecimal invoicedAmountCny;
    private String invoiceStatus;
}
