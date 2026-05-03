package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("regulation_sensitive_word")
public class RegulationSensitiveWord extends BaseEntity {
    private Long countryId;
    private String countryCode;
    private String countryName;
    
    private String wordType;
    private String sensitiveWord;
    private String sensitiveWordEn;
    private String regexPattern;
    
    private String matchScope;
    private String riskLevel;
    private String riskDescription;
    private String suggestReplacement;
    private String suggestAction;
    
    private String status;
    private String remark;
}
