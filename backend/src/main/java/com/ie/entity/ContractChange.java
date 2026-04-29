package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("contract_change")
public class ContractChange extends BaseEntity {
    private Long contractId;
    private String contractNo;
    private Integer beforeVersion;
    private Integer afterVersion;
    private String changeType;
    private String changeReason;
    private String changeContent;
    private String status;
    private LocalDateTime submitTime;
    private LocalDateTime approveTime;
    private Long approveBy;
    private String approveRemark;
}
