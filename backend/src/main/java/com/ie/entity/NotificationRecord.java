package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notification_record")
public class NotificationRecord extends BaseEntity {
    
    private String notifyNo;
    
    private String notifyType;
    
    private String platform;
    
    private String businessType;
    
    private Long businessId;
    
    private String businessNo;
    
    private String title;
    
    private String content;
    
    private String receivers;
    
    private String ccReceivers;
    
    private String requestParams;
    
    private String responseResult;
    
    private String status;
    
    private String errorMessage;
    
    private Integer retryCount;
    
    private LocalDateTime sentTime;
    
    private LocalDateTime nextRetryTime;
    
    private String remark;
}
