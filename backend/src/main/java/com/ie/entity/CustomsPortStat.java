package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("customs_port_stat")
public class CustomsPortStat extends BaseEntity {
    private String customsCode;
    private String customsName;
    private String province;
    private String city;
    
    private Integer totalDeclarations;
    private Integer releasedCount;
    private Integer inspectionCount;
    private Integer rejectedCount;
    
    private BigDecimal avgSubmitDuration;
    private BigDecimal avgInspectionDuration;
    private BigDecimal avgReviewDuration;
    private BigDecimal avgTotalDuration;
    
    private BigDecimal maxSubmitDuration;
    private BigDecimal maxInspectionDuration;
    private BigDecimal maxTotalDuration;
    
    private BigDecimal inspectionRate;
    private BigDecimal rejectionRate;
    private BigDecimal efficiencyScore;
    
    private String heatLevel;
    private String heatColor;
    
    private LocalDate statDate;
    private String statPeriod;
}
