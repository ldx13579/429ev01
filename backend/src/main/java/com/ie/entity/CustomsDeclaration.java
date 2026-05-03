package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("customs_declaration")
public class CustomsDeclaration extends BaseEntity {
    private Long contractId;
    private String contractNo;
    
    private String declarationNo;
    private String declarationType;
    private String tradeType;
    private String tradeMode;
    private String customsCode;
    private String customsName;
    
    private String consignee;
    private String consignor;
    private String declarant;
    private String declarantPhone;
    
    private LocalDate declareDate;
    private String status;
    private String declarationStatus;
    
    private String transportMode;
    private String transportName;
    private String voyageNo;
    private String billNo;
    
    private String loadingPort;
    private String unloadingPort;
    private String destinationPort;
    
    private String currency;
    private BigDecimal totalAmount;
    private BigDecimal totalTax;
    
    private LocalDateTime submitTime;
    private LocalDateTime releaseTime;
    private String releaseNo;
    
    private String inspectionStatus;
    private LocalDateTime inspectionTime;
    private String inspectionRemark;
    
    private String remark;
}
