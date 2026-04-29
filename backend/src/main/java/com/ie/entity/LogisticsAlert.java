package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("logistics_alert")
public class LogisticsAlert extends BaseEntity {
    private Long shipmentId;
    private String shipmentNo;
    
    private String alertType;
    private String alertLevel;
    private String alertTitle;
    private String alertContent;
    
    private LocalDateTime alertTime;
    private String status;
    private Long handlerId;
    private String handlerName;
    private LocalDateTime handleTime;
    private String handleRemark;
}
