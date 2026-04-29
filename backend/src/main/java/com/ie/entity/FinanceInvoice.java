package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_invoice")
public class FinanceInvoice extends BaseEntity {
    private String invoiceNo;
    private Long contractId;
    private String contractNo;
    private String invoiceType;
    private String invoiceTitle;
    private String taxpayerId;
    private String address;
    private String phone;
    private String bankName;
    private String bankAccount;
    private String currency;
    private BigDecimal amount;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private BigDecimal taxRate;
    private LocalDate invoiceDate;
    private String invoiceContent;
    private String drawer;
    private String reviewer;
    private String payee;
    private String status;
    private String remark;
}
