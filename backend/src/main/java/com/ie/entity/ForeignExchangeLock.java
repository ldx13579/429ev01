package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("foreign_exchange_lock")
public class ForeignExchangeLock extends BaseEntity {
    private String lockNo;
    
    private Long contractId;
    private String contractNo;
    private String contractName;
    
    private String currency;
    private String currencyName;
    
    private BigDecimal contractAmount;
    private BigDecimal lockAmount;
    
    private String lockType;
    private String lockDirection;
    
    private BigDecimal lockRate;
    private BigDecimal marketRate;
    private BigDecimal rateDifference;
    
    private LocalDate startDate;
    private LocalDate maturityDate;
    private LocalDate deliveryDate;
    
    private BigDecimal feeAmount;
    private String feeCurrency;
    
    private String counterparty;
    private String counterpartyContact;
    private String counterpartyPhone;
    
    private String status;
    private String executionStatus;
    
    private BigDecimal finalRate;
    private LocalDateTime executeTime;
    private BigDecimal settleAmount;
    
    private BigDecimal profitLoss;
    private String profitLossType;
    
    private String initiator;
    private Long initiatorId;
    private LocalDateTime applyTime;
    private String applyRemark;
    
    private String approver;
    private Long approverId;
    private LocalDateTime approveTime;
    private String approveRemark;
}
