package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_communication")
public class CrmCommunication extends BaseEntity {
    private String businessType;
    private Long businessId;
    private String businessCode;
    private String communicationType;
    private String communicationTitle;
    private String communicationContent;
    private LocalDateTime communicationTime;
    private String contactPerson;
    private String communicator;
    private Long communicatorId;
    private String nextAction;
    private LocalDateTime nextActionTime;
    private String status;
    private String remark;
}
