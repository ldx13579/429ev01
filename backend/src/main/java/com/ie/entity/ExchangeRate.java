package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exchange_rate")
public class ExchangeRate extends BaseEntity {
    private String sourceCurrency;
    private String targetCurrency;
    private String currencyPair;
    
    private BigDecimal buyRate;
    private BigDecimal sellRate;
    private BigDecimal middleRate;
    private BigDecimal cashBuyRate;
    private BigDecimal cashSellRate;
    
    private LocalDateTime rateTime;
    private LocalDate rateDate;
    private String dataSource;
    
    private BigDecimal dailyChange;
    private BigDecimal dailyChangePercent;
    private BigDecimal weeklyChangePercent;
    private BigDecimal monthlyChangePercent;
    
    private String status;
}
