package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_verify")
public class FinanceVerify extends BaseEntity {
    private String verifyNo;
    private Long contractId;
    private String contractNo;
    private String verifyType;
    private String currency;
    private BigDecimal amount;
    private BigDecimal amountCny;
    private BigDecimal exchangeRate;
    private LocalDate verifyDate;
    private String customsDeclarationNo;
    private String verificationNo;
    private String status;
    private String remark;
}
