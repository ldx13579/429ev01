package com.ie.service;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ie.common.BusinessException;
import com.ie.common.PageResult;
import com.ie.entity.*;
import com.ie.mapper.*;
import com.ie.utils.NoGenerator;
import com.ie.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final NotificationConfigMapper configMapper;
    private final NotificationRecordMapper recordMapper;
    private final ExchangeRateAlertMapper alertMapper;
    private final ContractMapper contractMapper;
    private final NoGenerator noGenerator;
    
    private final String NOTIFY_TYPE_EXCHANGE = "EXCHANGE_ALERT";
    private final String NOTIFY_TYPE_RISK = "RISK_SCAN";
    
    private final String PLATFORM_WECHAT = "WECHAT";
    private final String PLATFORM_EMAIL = "EMAIL";
    private final String PLATFORM_DINGTALK = "DINGTALK";
    
    private final String STATUS_PENDING = "PENDING";
    private final String STATUS_SUCCESS = "SUCCESS";
    private final String STATUS_FAILED = "FAILED";
    
    @Transactional
    public Long createConfig(NotificationConfig config) {
        config.setStatus("ACTIVE");
        configMapper.insert(config);
        return config.getId();
    }
    
    public PageResult<NotificationConfig> getConfigPage(Long current, Long size,
            String notifyType, String platform, String status) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<NotificationConfig> page = 
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(current, size);
        
        LambdaQueryWrapper<NotificationConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(notifyType), NotificationConfig::getNotifyType, notifyType)
                .eq(StringUtils.hasText(platform), NotificationConfig::getPlatform, platform)
                .eq(StringUtils.hasText(status), NotificationConfig::getStatus, status)
                .orderByDesc(NotificationConfig::getIsDefault)
                .orderByAsc(NotificationConfig::getId);
        
        var result = configMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public NotificationConfig getDefaultConfig(String notifyType, String platform) {
        return configMapper.selectOne(
                new LambdaQueryWrapper<NotificationConfig>()
                        .eq(NotificationConfig::getNotifyType, notifyType)
                        .eq(NotificationConfig::getPlatform, platform)
                        .eq(NotificationConfig::getIsDefault, true)
                        .eq(NotificationConfig::getStatus, "ACTIVE")
                        .last("LIMIT 1"));
    }
    
    public NotificationConfig getConfigById(Long id) {
        return configMapper.selectById(id);
    }
    
    @Transactional
    public boolean updateConfig(NotificationConfig config) {
        NotificationConfig exist = configMapper.selectById(config.getId());
        if (exist == null) {
            throw new BusinessException("配置不存在");
        }
        configMapper.updateById(config);
        return true;
    }
    
    @Async
    @Transactional
    public void sendExchangeAlert(Long alertId) {
        ExchangeRateAlert alert = alertMapper.selectById(alertId);
        if (alert == null) {
            return;
        }
        
        NotificationConfig wechatConfig = getDefaultConfig(NOTIFY_TYPE_EXCHANGE, PLATFORM_WECHAT);
        NotificationConfig emailConfig = getDefaultConfig(NOTIFY_TYPE_EXCHANGE, PLATFORM_EMAIL);
        
        if (wechatConfig != null) {
            sendWechatAlert(alert, wechatConfig);
        }
        
        if (emailConfig != null) {
            sendEmailAlert(alert, emailConfig);
        }
    }
    
    private void sendWechatAlert(ExchangeRateAlert alert, NotificationConfig config) {
        NotificationRecord record = createNotificationRecord(
                NOTIFY_TYPE_EXCHANGE, PLATFORM_WECHAT, alert.getContractId(), alert.getContractNo(),
                buildWechatAlertTitle(alert), buildWechatAlertContent(alert), config.getWechatWebhookUrl()
        );
        
        try {
            String webhookUrl = config.getWechatWebhookUrl();
            if (!StringUtils.hasText(webhookUrl)) {
                updateRecordStatus(record, STATUS_FAILED, "Webhook URL为空");
                return;
            }
            
            JSONObject body = new JSONObject();
            body.put("msgtype", "markdown");
            
            JSONObject markdown = new JSONObject();
            markdown.put("content", buildWechatMarkdownContent(alert, config));
            body.put("markdown", markdown);
            
            if (StringUtils.hasText(config.getWechatMentionedList())) {
                JSONObject at = new JSONObject();
                at.put("mentioned_list", Arrays.asList(config.getWechatMentionedList().split(",")));
                body.put("at", at);
            }
            
            String sign = generateWechatSign(config.getWechatSecretKey());
            String url = webhookUrl + (webhookUrl.contains("?") ? "&" : "?") + "timestamp=" + 
                    System.currentTimeMillis() / 1000 + "&sign=" + sign;
            
            HttpResponse response = HttpRequest.post(url)
                    .header("Content-Type", "application/json")
                    .body(body.toString())
                    .execute();
            
            String result = response.body();
            record.setResponseResult(result);
            
            JSONObject jsonResult = JSONUtil.parseObj(result);
            Integer errcode = jsonResult.getInt("errcode");
            
            if (errcode != null && errcode == 0) {
                updateRecordStatus(record, STATUS_SUCCESS, null);
            } else {
                updateRecordStatus(record, STATUS_FAILED, jsonResult.getStr("errmsg", "发送失败"));
            }
            
        } catch (Exception e) {
            log.error("发送企业微信提醒失败", e);
            updateRecordStatus(record, STATUS_FAILED, e.getMessage());
        }
    }
    
    private void sendEmailAlert(ExchangeRateAlert alert, NotificationConfig config) {
        NotificationRecord record = createNotificationRecord(
                NOTIFY_TYPE_EXCHANGE, PLATFORM_EMAIL, alert.getContractId(), alert.getContractNo(),
                buildEmailAlertTitle(alert), buildEmailAlertContent(alert), config.getSmtpTo()
        );
        
        try {
            JavaMailSender mailSender = createMailSender(config);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            
            helper.setFrom(config.getSmtpFrom(), config.getSmtpFromName() != null ? config.getSmtpFromName() : "进出口管理系统");
            helper.setTo(config.getSmtpTo().split(","));
            helper.setSubject(buildEmailAlertTitle(alert));
            helper.setText(buildEmailHtmlContent(alert), true);
            
            if (StringUtils.hasText(config.getSmtpCc())) {
                helper.setCc(config.getSmtpCc().split(","));
            }
            
            mailSender.send(message);
            updateRecordStatus(record, STATUS_SUCCESS, null);
            
        } catch (Exception e) {
            log.error("发送邮件提醒失败", e);
            updateRecordStatus(record, STATUS_FAILED, e.getMessage());
        }
    }
    
    private JavaMailSender createMailSender(NotificationConfig config) {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(config.getSmtpHost());
        mailSender.setPort(config.getSmtpPort() != null ? config.getSmtpPort() : 587);
        mailSender.setUsername(config.getSmtpUsername());
        mailSender.setPassword(config.getSmtpPassword());
        
        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", config.getSmtpStartTlsEnabled() != null ? config.getSmtpStartTlsEnabled() : true);
        props.put("mail.smtp.ssl.enable", config.getSmtpSslEnabled() != null ? config.getSmtpSslEnabled() : false);
        
        return mailSender;
    }
    
    private String generateWechatSign(String secretKey) {
        if (!StringUtils.hasText(secretKey)) {
            return "";
        }
        long timestamp = System.currentTimeMillis() / 1000;
        String stringToSign = timestamp + "\n" + secretKey;
        return SecureUtil.hmacSha256(secretKey).digestBase64(stringToSign);
    }
    
    private String buildWechatAlertTitle(ExchangeRateAlert alert) {
        return "汇率波动提醒 - " + alert.getCurrency();
    }
    
    private String buildWechatMarkdownContent(ExchangeRateAlert alert, NotificationConfig config) {
        StringBuilder sb = new StringBuilder();
        sb.append("## 汇率波动提醒\n\n");
        sb.append("> ").append(getAlertLevelText(alert.getAlertLevel())).append("\n\n");
        sb.append("**货币**: ").append(alert.getCurrency()).append("(").append(alert.getCurrencyName()).append(")\n");
        sb.append("**当前汇率**: ").append(alert.getCurrentRate()).append("\n");
        
        if (alert.getChangePercent() != null) {
            String changeIcon = alert.getChangePercent().compareTo(java.math.BigDecimal.ZERO) >= 0 ? "📈" : "📉";
            sb.append("**变化幅度**: ").append(changeIcon).append(" ").append(alert.getChangePercent()).append("%\n");
        }
        
        if (alert.getContractNo() != null) {
            sb.append("\n---\n\n");
            sb.append("**关联合同**:\n");
            sb.append("- 合同编号: ").append(alert.getContractNo()).append("\n");
            sb.append("- 合同名称: ").append(alert.getContractName() != null ? alert.getContractName() : "-").append("\n");
            sb.append("- 合同金额: ").append(alert.getCurrency()).append(" ").append(alert.getContractAmount()).append("\n");
        }
        
        sb.append("\n---\n\n");
        sb.append("**建议**: ").append(alert.getSuggestAction() != null ? alert.getSuggestAction() : "请及时关注汇率波动，评估是否需要锁汇。").append("\n");
        sb.append("**触发时间**: ").append(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        
        return sb.toString();
    }
    
    private String buildEmailAlertTitle(ExchangeRateAlert alert) {
        return "[汇率预警] " + alert.getCurrency() + " 波动超过阈值 - " + getAlertLevelText(alert.getAlertLevel());
    }
    
    private String buildEmailAlertContent(ExchangeRateAlert alert) {
        StringBuilder sb = new StringBuilder();
        sb.append("尊敬的跟单员：\n\n");
        sb.append("系统检测到汇率波动已超过预警阈值，请及时关注。\n\n");
        sb.append("【预警信息】\n");
        sb.append("货币: ").append(alert.getCurrency()).append("(").append(alert.getCurrencyName()).append(")\n");
        sb.append("当前汇率: ").append(alert.getCurrentRate()).append("\n");
        sb.append("变化幅度: ").append(alert.getChangePercent()).append("%\n");
        sb.append("预警等级: ").append(getAlertLevelText(alert.getAlertLevel())).append("\n\n");
        
        if (alert.getContractNo() != null) {
            sb.append("【关联合同】\n");
            sb.append("合同编号: ").append(alert.getContractNo()).append("\n");
            sb.append("合同名称: ").append(alert.getContractName() != null ? alert.getContractName() : "-").append("\n");
            sb.append("合同金额: ").append(alert.getCurrency()).append(" ").append(alert.getContractAmount()).append("\n\n");
        }
        
        sb.append("【建议措施】\n");
        sb.append(alert.getSuggestAction() != null ? alert.getSuggestAction() : "请评估是否需要发起锁汇申请以锁定汇率风险。").append("\n\n");
        sb.append("此邮件由系统自动发送，请勿回复。\n");
        sb.append("发送时间: ").append(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        return sb.toString();
    }
    
    private String buildEmailHtmlContent(ExchangeRateAlert alert) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style=\"font-family: Arial, sans-serif; padding: 20px;\">");
        sb.append("<div style=\"max-width: 800px; margin: 0 auto;\">");
        
        String headerColor = "CRITICAL".equals(alert.getAlertLevel()) ? "#dc3545" : "#ffc107";
        sb.append("<div style=\"background-color: ").append(headerColor).append("; color: white; padding: 15px; border-radius: 5px;\">");
        sb.append("<h2 style=\"margin: 0;\">汇率波动预警</h2>");
        sb.append("<p style=\"margin: 5px 0 0 0;\">预警等级: ").append(getAlertLevelText(alert.getAlertLevel())).append("</p>");
        sb.append("</div>");
        
        sb.append("<div style=\"margin-top: 20px; padding: 15px; background-color: #f8f9fa; border-radius: 5px;\">");
        sb.append("<h3 style=\"margin-top: 0;\">预警详情</h3>");
        sb.append("<table style=\"width: 100%; border-collapse: collapse;\">");
        sb.append("<tr><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\"><strong>货币</strong></td><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\">").append(alert.getCurrency()).append(" (").append(alert.getCurrencyName()).append(")</td></tr>");
        sb.append("<tr><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\"><strong>当前汇率</strong></td><td style=\"padding: 8px; border-bottom: 1px solid #ddd; font-size: 18px; font-weight: bold;\">").append(alert.getCurrentRate()).append("</td></tr>");
        sb.append("<tr><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\"><strong>变化幅度</strong></td><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\">").append(alert.getChangePercent()).append("%</td></tr>");
        sb.append("</table>");
        sb.append("</div>");
        
        if (alert.getContractNo() != null) {
            sb.append("<div style=\"margin-top: 20px; padding: 15px; background-color: #e7f5ff; border-radius: 5px;\">");
            sb.append("<h3 style=\"margin-top: 0;\">关联合同</h3>");
            sb.append("<table style=\"width: 100%; border-collapse: collapse;\">");
            sb.append("<tr><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\"><strong>合同编号</strong></td><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\">").append(alert.getContractNo()).append("</td></tr>");
            sb.append("<tr><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\"><strong>合同名称</strong></td><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\">").append(alert.getContractName() != null ? alert.getContractName() : "-").append("</td></tr>");
            sb.append("<tr><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\"><strong>合同金额</strong></td><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\">").append(alert.getCurrency()).append(" ").append(alert.getContractAmount()).append("</td></tr>");
            sb.append("</table>");
            sb.append("</div>");
        }
        
        sb.append("<div style=\"margin-top: 20px; padding: 15px; background-color: #fff3cd; border-radius: 5px; border-left: 4px solid #ffc107;\">");
        sb.append("<h4 style=\"margin-top: 0; color: #856404;\">建议措施</h4>");
        sb.append("<p style=\"margin: 0; color: #856404;\">").append(alert.getSuggestAction() != null ? alert.getSuggestAction() : "请评估是否需要发起锁汇申请以锁定汇率风险。").append("</p>");
        sb.append("</div>");
        
        sb.append("<div style=\"margin-top: 30px; padding-top: 15px; border-top: 1px solid #ddd; color: #6c757d; font-size: 12px;\">");
        sb.append("<p>此邮件由系统自动发送，请勿回复。</p>");
        sb.append("<p>发送时间: ").append(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("</p>");
        sb.append("</div>");
        
        sb.append("</div></body></html>");
        return sb.toString();
    }
    
    private String getAlertLevelText(String alertLevel) {
        switch (alertLevel) {
            case "CRITICAL":
                return "紧急预警";
            case "WARNING":
                return "警告";
            default:
                return "提醒";
        }
    }
    
    @Transactional
    public NotificationRecord createNotificationRecord(String notifyType, String platform,
            Long businessId, String businessNo, String title, String content, String receivers) {
        NotificationRecord record = new NotificationRecord();
        record.setNotifyNo(noGenerator.generatePaymentNo());
        record.setNotifyType(notifyType);
        record.setPlatform(platform);
        record.setBusinessId(businessId);
        record.setBusinessNo(businessNo);
        record.setTitle(title);
        record.setContent(content);
        record.setReceivers(receivers);
        record.setStatus(STATUS_PENDING);
        record.setRetryCount(0);
        recordMapper.insert(record);
        return record;
    }
    
    @Transactional
    public void updateRecordStatus(NotificationRecord record, String status, String errorMessage) {
        record.setStatus(status);
        record.setErrorMessage(errorMessage);
        record.setSentTime(LocalDateTime.now());
        recordMapper.updateById(record);
    }
    
    @Async
    @Transactional
    public void sendRiskScanAlert(Long scanId, String resultStatus, List<Map<String, Object>> risks) {
        NotificationConfig wechatConfig = getDefaultConfig(NOTIFY_TYPE_RISK, PLATFORM_WECHAT);
        NotificationConfig emailConfig = getDefaultConfig(NOTIFY_TYPE_RISK, PLATFORM_EMAIL);
        
        DeclarationRiskScan scan = null;
        if (wechatConfig != null || emailConfig != null) {
            try {
                scan = getRiskScanById(scanId);
            } catch (Exception e) {
                log.warn("获取风险扫描记录失败", e);
            }
        }
        
        if (wechatConfig != null) {
            sendWechatRiskAlert(scan, resultStatus, risks, wechatConfig);
        }
        
        if (emailConfig != null) {
            sendEmailRiskAlert(scan, resultStatus, risks, emailConfig);
        }
    }
    
    private void sendWechatRiskAlert(DeclarationRiskScan scan, String resultStatus, 
            List<Map<String, Object>> risks, NotificationConfig config) {
        String title = buildRiskAlertTitle(resultStatus);
        String content = buildRiskAlertContent(scan, resultStatus, risks);
        
        NotificationRecord record = createNotificationRecord(
                NOTIFY_TYPE_RISK, PLATFORM_WECHAT, 
                scan != null ? scan.getDeclarationId() : null,
                scan != null ? scan.getDeclarationNo() : null,
                title, content, config.getWechatWebhookUrl()
        );
        
        try {
            String webhookUrl = config.getWechatWebhookUrl();
            if (!StringUtils.hasText(webhookUrl)) {
                updateRecordStatus(record, STATUS_FAILED, "Webhook URL为空");
                return;
            }
            
            JSONObject body = new JSONObject();
            body.put("msgtype", "markdown");
            
            JSONObject markdown = new JSONObject();
            markdown.put("content", buildRiskMarkdownContent(scan, resultStatus, risks));
            body.put("markdown", markdown);
            
            String sign = generateWechatSign(config.getWechatSecretKey());
            String url = webhookUrl + (webhookUrl.contains("?") ? "&" : "?") + "timestamp=" + 
                    System.currentTimeMillis() / 1000 + "&sign=" + sign;
            
            HttpResponse response = HttpRequest.post(url)
                    .header("Content-Type", "application/json")
                    .body(body.toString())
                    .execute();
            
            String result = response.body();
            record.setResponseResult(result);
            
            JSONObject jsonResult = JSONUtil.parseObj(result);
            Integer errcode = jsonResult.getInt("errcode");
            
            if (errcode != null && errcode == 0) {
                updateRecordStatus(record, STATUS_SUCCESS, null);
            } else {
                updateRecordStatus(record, STATUS_FAILED, jsonResult.getStr("errmsg", "发送失败"));
            }
            
        } catch (Exception e) {
            log.error("发送企业微信风险提醒失败", e);
            updateRecordStatus(record, STATUS_FAILED, e.getMessage());
        }
    }
    
    private void sendEmailRiskAlert(DeclarationRiskScan scan, String resultStatus,
            List<Map<String, Object>> risks, NotificationConfig config) {
        String title = buildRiskAlertTitle(resultStatus);
        String content = buildRiskAlertContent(scan, resultStatus, risks);
        
        NotificationRecord record = createNotificationRecord(
                NOTIFY_TYPE_RISK, PLATFORM_EMAIL,
                scan != null ? scan.getDeclarationId() : null,
                scan != null ? scan.getDeclarationNo() : null,
                title, content, config.getSmtpTo()
        );
        
        try {
            JavaMailSender mailSender = createMailSender(config);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            
            helper.setFrom(config.getSmtpFrom(), config.getSmtpFromName() != null ? config.getSmtpFromName() : "进出口管理系统");
            helper.setTo(config.getSmtpTo().split(","));
            helper.setSubject(title);
            helper.setText(buildRiskEmailHtmlContent(scan, resultStatus, risks), true);
            
            mailSender.send(message);
            updateRecordStatus(record, STATUS_SUCCESS, null);
            
        } catch (Exception e) {
            log.error("发送邮件风险提醒失败", e);
            updateRecordStatus(record, STATUS_FAILED, e.getMessage());
        }
    }
    
    private String buildRiskAlertTitle(String resultStatus) {
        switch (resultStatus) {
            case "BLOCKED":
                return "报关风险扫描 - 发现高风险项";
            case "WARNING":
                return "报关风险扫描 - 发现中风险项";
            case "CAUTION":
                return "报关风险扫描 - 发现低风险项";
            default:
                return "报关风险扫描完成";
        }
    }
    
    private String buildRiskAlertContent(DeclarationRiskScan scan, String resultStatus, 
            List<Map<String, Object>> risks) {
        StringBuilder sb = new StringBuilder();
        sb.append("报关风险扫描结果：").append(getRiskResultText(resultStatus)).append("\n\n");
        
        if (scan != null) {
            sb.append("报关单号: ").append(scan.getDeclarationNo() != null ? scan.getDeclarationNo() : "-").append("\n");
            sb.append("合同编号: ").append(scan.getContractNo() != null ? scan.getContractNo() : "-").append("\n");
            sb.append("目的国: ").append(scan.getDestinationCountry() != null ? scan.getDestinationCountry() : "-").append("\n\n");
        }
        
        sb.append("风险统计: 总风险 ").append(risks.size()).append(" 项\n");
        
        long highRisk = risks.stream().filter(r -> "HIGH".equals(r.get("riskLevel"))).count();
        long mediumRisk = risks.stream().filter(r -> "MEDIUM".equals(r.get("riskLevel"))).count();
        long lowRisk = risks.stream().filter(r -> "LOW".equals(r.get("riskLevel"))).count();
        
        sb.append("- 高风险: ").append(highRisk).append(" 项\n");
        sb.append("- 中风险: ").append(mediumRisk).append(" 项\n");
        sb.append("- 低风险: ").append(lowRisk).append(" 项\n\n");
        
        if (highRisk > 0) {
            sb.append("⚠️ 存在高风险项，建议立即修改!\n");
        }
        
        return sb.toString();
    }
    
    private String buildRiskMarkdownContent(DeclarationRiskScan scan, String resultStatus,
            List<Map<String, Object>> risks) {
        StringBuilder sb = new StringBuilder();
        
        String statusColor = "BLOCKED".equals(resultStatus) ? "#dc3545" : 
                             "WARNING".equals(resultStatus) ? "#ffc107" : "#17a2b8";
        
        sb.append("## 报关风险扫描结果\n\n");
        sb.append("> **扫描状态**: <font color=\"").append(statusColor).append("\">")
          .append(getRiskResultText(resultStatus)).append("</font>\n\n");
        
        if (scan != null) {
            sb.append("**基本信息**:\n");
            sb.append("- 报关单号: ").append(scan.getDeclarationNo() != null ? scan.getDeclarationNo() : "-").append("\n");
            sb.append("- 合同编号: ").append(scan.getContractNo() != null ? scan.getContractNo() : "-").append("\n");
            sb.append("- 目的国: ").append(scan.getDestinationCountry() != null ? scan.getDestinationCountry() : "-").append("\n\n");
        }
        
        long highRisk = risks.stream().filter(r -> "HIGH".equals(r.get("riskLevel"))).count();
        long mediumRisk = risks.stream().filter(r -> "MEDIUM".equals(r.get("riskLevel"))).count();
        long lowRisk = risks.stream().filter(r -> "LOW".equals(r.get("riskLevel"))).count();
        
        sb.append("**风险统计**:\n");
        sb.append("- 总风险数: ").append(risks.size()).append(" 项\n");
        sb.append("- <font color=\"#dc3545\">高风险: ").append(highRisk).append(" 项</font>\n");
        sb.append("- <font color=\"#ffc107\">中风险: ").append(mediumRisk).append(" 项</font>\n");
        sb.append("- <font color=\"#17a2b8\">低风险: ").append(lowRisk).append(" 项</font>\n\n");
        
        if (!risks.isEmpty()) {
            sb.append("**风险明细**:\n");
            int count = 0;
            for (Map<String, Object> risk : risks) {
                if (count >= 5) {
                    sb.append("- ... 更多风险请查看系统\n");
                    break;
                }
                String level = (String) risk.get("riskLevel");
                String levelColor = "HIGH".equals(level) ? "#dc3545" : 
                                    "MEDIUM".equals(level) ? "#ffc107" : "#17a2b8";
                sb.append("- <font color=\"").append(levelColor).append("\">")
                  .append(getRiskLevelText(level)).append("</font>: ")
                  .append(risk.get("riskDescription") != null ? risk.get("riskDescription") : "-")
                  .append("\n");
                count++;
            }
        }
        
        sb.append("\n---\n\n");
        sb.append("**扫描时间**: ").append(LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        
        if ("BLOCKED".equals(resultStatus)) {
            sb.append("\n> **⚠️ 注意**: 存在高风险项，<font color=\"#dc3545\">不建议提交报关</font>，请先处理风险项。\n");
        } else if ("WARNING".equals(resultStatus)) {
            sb.append("\n> **⚠️ 注意**: 存在中风险项，请检查后再提交报关。\n");
        }
        
        return sb.toString();
    }
    
    private String buildRiskEmailHtmlContent(DeclarationRiskScan scan, String resultStatus,
            List<Map<String, Object>> risks) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style=\"font-family: Arial, sans-serif; padding: 20px;\">");
        sb.append("<div style=\"max-width: 800px; margin: 0 auto;\">");
        
        String headerColor = "BLOCKED".equals(resultStatus) ? "#dc3545" : 
                             "WARNING".equals(resultStatus) ? "#ffc107" : "#17a2b8";
        
        sb.append("<div style=\"background-color: ").append(headerColor).append("; color: white; padding: 15px; border-radius: 5px;\">");
        sb.append("<h2 style=\"margin: 0;\">报关风险扫描结果</h2>");
        sb.append("<p style=\"margin: 5px 0 0 0;\">状态: ").append(getRiskResultText(resultStatus)).append("</p>");
        sb.append("</div>");
        
        if (scan != null) {
            sb.append("<div style=\"margin-top: 20px; padding: 15px; background-color: #f8f9fa; border-radius: 5px;\">");
            sb.append("<h3 style=\"margin-top: 0;\">基本信息</h3>");
            sb.append("<table style=\"width: 100%; border-collapse: collapse;\">");
            sb.append("<tr><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\"><strong>报关单号</strong></td><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\">").append(scan.getDeclarationNo() != null ? scan.getDeclarationNo() : "-").append("</td></tr>");
            sb.append("<tr><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\"><strong>合同编号</strong></td><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\">").append(scan.getContractNo() != null ? scan.getContractNo() : "-").append("</td></tr>");
            sb.append("<tr><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\"><strong>目的国</strong></td><td style=\"padding: 8px; border-bottom: 1px solid #ddd;\">").append(scan.getDestinationCountry() != null ? scan.getDestinationCountry() : "-").append("</td></tr>");
            sb.append("</table>");
            sb.append("</div>");
        }
        
        long highRisk = risks.stream().filter(r -> "HIGH".equals(r.get("riskLevel"))).count();
        long mediumRisk = risks.stream().filter(r -> "MEDIUM".equals(r.get("riskLevel"))).count();
        long lowRisk = risks.stream().filter(r -> "LOW".equals(r.get("riskLevel"))).count();
        
        sb.append("<div style=\"margin-top: 20px; padding: 15px; background-color: #e7f5ff; border-radius: 5px;\">");
        sb.append("<h3 style=\"margin-top: 0;\">风险统计</h3>");
        sb.append("<div style=\"display: flex; gap: 20px;\">");
        sb.append("<div style=\"padding: 15px; background-color: white; border-radius: 5px; text-align: center;\"><div style=\"font-size: 24px; font-weight: bold;\">").append(risks.size()).append("</div><div style=\"color: #6c757d;\">总风险</div></div>");
        sb.append("<div style=\"padding: 15px; background-color: #f8d7da; border-radius: 5px; text-align: center;\"><div style=\"font-size: 24px; font-weight: bold; color: #dc3545;\">").append(highRisk).append("</div><div style=\"color: #721c24;\">高风险</div></div>");
        sb.append("<div style=\"padding: 15px; background-color: #fff3cd; border-radius: 5px; text-align: center;\"><div style=\"font-size: 24px; font-weight: bold; color: #856404;\">").append(mediumRisk).append("</div><div style=\"color: #856404;\">中风险</div></div>");
        sb.append("<div style=\"padding: 15px; background-color: #d1ecf1; border-radius: 5px; text-align: center;\"><div style=\"font-size: 24px; font-weight: bold; color: #0c5460;\">").append(lowRisk).append("</div><div style=\"color: #0c5460;\">低风险</div></div>");
        sb.append("</div></div>");
        
        if (!risks.isEmpty()) {
            sb.append("<div style=\"margin-top: 20px; padding: 15px; background-color: #f8f9fa; border-radius: 5px;\">");
            sb.append("<h3 style=\"margin-top: 0;\">风险明细</h3>");
            sb.append("<table style=\"width: 100%; border-collapse: collapse;\">");
            sb.append("<thead><tr style=\"background-color: #e9ecef;\"><th style=\"padding: 10px; text-align: left; border: 1px solid #dee2e6;\">风险等级</th><th style=\"padding: 10px; text-align: left; border: 1px solid #dee2e6;\">风险描述</th><th style=\"padding: 10px; text-align: left; border: 1px solid #dee2e6;\">建议措施</th></tr></thead>");
            sb.append("<tbody>");
            
            int count = 0;
            for (Map<String, Object> risk : risks) {
                if (count >= 10) {
                    sb.append("<tr><td colspan=\"3\" style=\"padding: 10px; text-align: center; border: 1px solid #dee2e6; color: #6c757d;\">... 更多风险请查看系统</td></tr>");
                    break;
                }
                String level = (String) risk.get("riskLevel");
                String levelColor = "HIGH".equals(level) ? "#dc3545" : 
                                    "MEDIUM".equals(level) ? "#ffc107" : "#17a2b8";
                String levelBg = "HIGH".equals(level) ? "#f8d7da" : 
                                 "MEDIUM".equals(level) ? "#fff3cd" : "#d1ecf1";
                
                sb.append("<tr>");
                sb.append("<td style=\"padding: 10px; border: 1px solid #dee2e6; background-color: ").append(levelBg).append(";\"><span style=\"color: ").append(levelColor).append("; font-weight: bold;\">").append(getRiskLevelText(level)).append("</span></td>");
                sb.append("<td style=\"padding: 10px; border: 1px solid #dee2e6;\">").append(risk.get("riskDescription") != null ? risk.get("riskDescription") : "-").append("</td>");
                sb.append("<td style=\"padding: 10px; border: 1px solid #dee2e6;\">").append(risk.get("suggestAction") != null ? risk.get("suggestAction") : "-").append("</td>");
                sb.append("</tr>");
                count++;
            }
            sb.append("</tbody></table>");
            sb.append("</div>");
        }
        
        if ("BLOCKED".equals(resultStatus)) {
            sb.append("<div style=\"margin-top: 20px; padding: 15px; background-color: #f8d7da; border-radius: 5px; border-left: 4px solid #dc3545;\">");
            sb.append("<h4 style=\"margin-top: 0; color: #721c24;\">⚠️ 重要提示</h4>");
            sb.append("<p style=\"margin: 0; color: #721c24;\">存在高风险项，<strong>不建议提交报关</strong>。请先处理风险项，确认无误后再提交。</p>");
            sb.append("</div>");
        }
        
        sb.append("<div style=\"margin-top: 30px; padding-top: 15px; border-top: 1px solid #ddd; color: #6c757d; font-size: 12px;\">");
        sb.append("<p>此邮件由系统自动发送，请勿回复。</p>");
        sb.append("<p>扫描时间: ").append(LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("</p>");
        sb.append("</div>");
        
        sb.append("</div></body></html>");
        return sb.toString();
    }
    
    private String getRiskResultText(String resultStatus) {
        switch (resultStatus) {
            case "BLOCKED":
                return "阻止提交 - 存在高风险";
            case "WARNING":
                return "警告 - 存在中风险";
            case "CAUTION":
                return "注意 - 存在低风险";
            case "PASSED":
                return "通过 - 无风险";
            default:
                return "扫描完成";
        }
    }
    
    private String getRiskLevelText(String riskLevel) {
        switch (riskLevel) {
            case "HIGH":
                return "高风险";
            case "MEDIUM":
                return "中风险";
            case "LOW":
                return "低风险";
            default:
                return "未知";
        }
    }
    
    private DeclarationRiskScan getRiskScanById(Long scanId) {
        return null;
    }
    
    public PageResult<NotificationRecord> getRecordPage(Long current, Long size,
            String notifyType, String platform, String status, String businessNo) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<NotificationRecord> page = 
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(current, size);
        
        LambdaQueryWrapper<NotificationRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(notifyType), NotificationRecord::getNotifyType, notifyType)
                .eq(StringUtils.hasText(platform), NotificationRecord::getPlatform, platform)
                .eq(StringUtils.hasText(status), NotificationRecord::getStatus, status)
                .like(StringUtils.hasText(businessNo), NotificationRecord::getBusinessNo, businessNo)
                .orderByDesc(NotificationRecord::getCreateTime);
        
        var result = recordMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
}
