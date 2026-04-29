package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_profit")
public class FinanceProfit extends BaseEntity {
    private Long contractId;
    private String contractNo;
    private String contractType;
    private String currency;
    private BigDecimal salesAmount;
    private BigDecimal salesAmountCny;
    private BigDecimal costAmount;
    private BigDecimal costAmountCny;
    private BigDecimal freight;
    private BigDecimal insurance;
    private BigDecimal otherExpenses;
    private BigDecimal taxAmount;
    private BigDecimal taxRefund;
    private BigDecimal exchangeGain;
    private BigDecimal exchangeLoss;
    private BigDecimal profitAmount;
    private BigDecimal profitMargin;
    private String status;
    private String remark;
}
