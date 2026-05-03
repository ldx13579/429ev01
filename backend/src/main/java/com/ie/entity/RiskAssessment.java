package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("risk_assessment")
public class RiskAssessment extends BaseEntity {
    
    private String assessmentNo;
    
    private String assessmentType;
    
    private Long contractId;
    private String contractNo;
    private String contractName;
    
    private String currency;
    private String currencyName;
    
    private BigDecimal contractAmount;
    private BigDecimal contractAmountCny;
    
    private BigDecimal receivedAmount;
    private BigDecimal receivedAmountCny;
    
    private BigDecimal remainingAmount;
    private BigDecimal remainingAmountCny;
    
    private BigDecimal currentRate;
    private BigDecimal contractRate;
    
    private BigDecimal rateDifference;
    
    private Long lockId;
    private String lockNo;
    private BigDecimal lockAmount;
    private BigDecimal lockRate;
    private BigDecimal lockCost;
    
    private BigDecimal unrealizedProfitLoss;
    private String profitLossType;
    
    private BigDecimal riskScore;
    private String riskLevel;
    
    private String assessmentStatus;
    private String assessmentResult;
    private String suggestAction;
    
    private String handler;
    private Long handlerId;
    private LocalDateTime handleTime;
    
    private String remark;
}
