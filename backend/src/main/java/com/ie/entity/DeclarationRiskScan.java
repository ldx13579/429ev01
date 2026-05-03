package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("declaration_risk_scan")
public class DeclarationRiskScan extends BaseEntity {
    private Long declarationId;
    private String declarationNo;
    private String contractNo;
    private String destinationCountry;
    
    private Long countryId;
    private String countryName;
    
    private Integer totalRisks;
    private Integer highRisks;
    private Integer mediumRisks;
    private Integer lowRisks;
    
    private String scanStatus;
    private String resultStatus;
    private String suggestAction;
    
    private String scannedBy;
    private Long scannedById;
}
