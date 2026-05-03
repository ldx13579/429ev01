package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exchange_rate_alert")
public class ExchangeRateAlert extends BaseEntity {
    private String currency;
    private String currencyName;
    
    private String alertType;
    private String alertLevel;
    
    private BigDecimal currentRate;
    private BigDecimal previousRate;
    private BigDecimal changeAmount;
    private BigDecimal changePercent;
    
    private BigDecimal threshold;
    private String triggerCondition;
    
    private Long contractId;
    private String contractNo;
    private String contractName;
    private BigDecimal contractAmount;
    
    private String message;
    private String suggestAction;
    
    private String status;
    private Long handlerId;
    private String handlerName;
    private LocalDateTime handleTime;
    private String handleRemark;
}
