package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_tax_refund")
public class FinanceTaxRefund extends BaseEntity {
    private String refundNo;
    private Long contractId;
    private String contractNo;
    private String declarationNo;
    private String invoiceNo;
    private String goodsName;
    private String hsCode;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal amount;
    private BigDecimal taxAmount;
    private BigDecimal refundRate;
    private BigDecimal refundAmount;
    private LocalDate applyDate;
    private LocalDate approveDate;
    private LocalDate refundDate;
    private String status;
    private String remark;
    private String rejectReason;
}
