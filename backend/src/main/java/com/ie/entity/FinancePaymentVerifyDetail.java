package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_payment_verify_detail")
public class FinancePaymentVerifyDetail extends BaseEntity {
    private Long paymentId;
    private String paymentNo;
    private String verifyNo;
    private String currency;
    private BigDecimal verifyAmount;
    private BigDecimal verifyAmountCny;
    private BigDecimal exchangeRate;
    private LocalDateTime verifyTime;
    private Long verifyBy;
    private String verifyByName;
    private String verifyRemark;
    private String status;
}
