package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_transaction_record")
public class CrmTransactionRecord extends BaseEntity {
    private String transactionNo;
    private String businessType;
    private Long businessId;
    private String businessCode;
    private String contractNo;
    private String declarationNo;
    private String transactionType;
    private String transactionTitle;
    private LocalDate transactionDate;
    private String currency;
    private BigDecimal amount;
    private BigDecimal amountCny;
    private BigDecimal exchangeRate;
    private String status;
    private String remark;
}
