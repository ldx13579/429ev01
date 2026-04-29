package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("contract_approval")
public class ContractApproval extends BaseEntity {
    private Long contractId;
    private String contractNo;
    private Integer approvalLevel;
    private Long approverId;
    private String approverName;
    private String approvalStatus;
    private String approvalRemark;
    private LocalDateTime approvalTime;
    private Integer sort;
}
