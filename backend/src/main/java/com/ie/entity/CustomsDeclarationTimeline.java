package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("customs_declaration_timeline")
public class CustomsDeclarationTimeline extends BaseEntity {
    private Long declarationId;
    private String declarationNo;
    private String customsCode;
    private String customsName;
    
    private LocalDateTime submitTime;
    private Long submitDuration;
    
    private LocalDateTime inspectionStartTime;
    private LocalDateTime inspectionEndTime;
    private Long inspectionDuration;
    
    private LocalDateTime reviewStartTime;
    private LocalDateTime reviewEndTime;
    private Long reviewDuration;
    
    private LocalDateTime releaseTime;
    private Long totalDuration;
    
    private String inspectionType;
    private String inspectionResult;
    private String status;
    private String remark;
}
