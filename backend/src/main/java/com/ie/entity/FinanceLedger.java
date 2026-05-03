package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_ledger")
public class FinanceLedger extends BaseEntity {
    private String ledgerNo;
    private Long contractId;
    private String contractNo;
    private String ledgerType;
    private String businessType;
    private String customerName;
    private String supplierName;
    private String currency;
    private BigDecimal amount;
    private BigDecimal amountCny;
    private BigDecimal exchangeRate;
    private LocalDate dueDate;
    private LocalDate actualDate;
    private BigDecimal paidAmount;
    private BigDecimal unpaidAmount;
    private String status;
    private String remark;
}
