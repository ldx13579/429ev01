package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exchange_rate_config")
public class ExchangeRateConfig extends BaseEntity {
    private String currency;
    private String currencyName;
    
    private BigDecimal warningThresholdPercent;
    private BigDecimal criticalThresholdPercent;
    
    private BigDecimal targetRate;
    private BigDecimal acceptableRangeMin;
    private BigDecimal acceptableRangeMax;
    
    private String alertLevel;
    private String alertType;
    
    private String recipientType;
    private String recipients;
    
    private String status;
    private String remark;
}
