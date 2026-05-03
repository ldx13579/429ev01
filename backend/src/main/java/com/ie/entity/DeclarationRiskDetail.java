package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("declaration_risk_detail")
public class DeclarationRiskDetail extends BaseEntity {
    private Long scanId;
    private Long declarationId;
    private String declarationNo;
    
    private String riskType;
    private String riskSource;
    private String riskLevel;
    
    private String ruleType;
    private Long ruleId;
    private String ruleName;
    
    private String sensitiveWord;
    private String matchedContent;
    private String matchLocation;
    
    private String hsCode;
    private String goodsName;
    
    private String riskDescription;
    private String suggestAction;
    private String suggestReplacement;
    
    private String isIgnored;
    private String ignoreReason;
    private String isModified;
    private String modifiedContent;
    
    private String handler;
    private Long handlerId;
}
