package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notification_config")
public class NotificationConfig extends BaseEntity {
    
    private String configName;
    
    private String notifyType;
    
    private String platform;
    
    private String wechatWebhookUrl;
    private String wechatSecretKey;
    private String wechatMentionedList;
    private String wechatMentionedMobileList;
    
    private String smtpHost;
    private Integer smtpPort;
    private String smtpUsername;
    private String smtpPassword;
    private String smtpFrom;
    private String smtpFromName;
    private Boolean smtpSslEnabled;
    private Boolean smtpStartTlsEnabled;
    private String smtpTo;
    private String smtpCc;
    private String smtpBcc;
    
    private String dingtalkWebhookUrl;
    private String dingtalkSecretKey;
    private String dingtalkAtMobiles;
    private String dingtalkAtUserIds;
    private Boolean dingtalkAtAll;
    
    private String status;
    private Boolean isDefault;
    private String remark;
}
