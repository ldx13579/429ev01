package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("regulation_hs_rule")
public class RegulationHsRule extends BaseEntity {
    private Long countryId;
    private String countryCode;
    private String countryName;
    
    private String hsCode;
    private String hsCodeStart;
    private String hsCodeEnd;
    private String goodsName;
    
    private String ruleType;
    private String ruleCode;
    private String ruleName;
    private String ruleDescription;
    
    private String requirementType;
    private String requirementContent;
    private String penaltyDescription;
    
    private String riskLevel;
    private String suggestAction;
    
    private LocalDate effectiveDate;
    private LocalDate expiryDate;
    private String status;
    private String remark;
}
