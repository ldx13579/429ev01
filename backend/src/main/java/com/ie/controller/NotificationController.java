package com.ie.controller;

import com.ie.common.PageResult;
import com.ie.common.Result;
import com.ie.entity.*;
import com.ie.service.NotificationService;
import com.ie.service.RiskAssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "通知推送管理", description = "企业微信/邮件推送配置、通知记录")
@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationService notificationService;
    private final RiskAssessmentService riskAssessmentService;
    
    @Operation(summary = "创建通知配置")
    @PostMapping("/config")
    public Result<Long> createConfig(@RequestBody NotificationConfig config) {
        return Result.success("创建成功", notificationService.createConfig(config));
    }
    
    @Operation(summary = "分页查询通知配置")
    @GetMapping("/config/page")
    public Result<PageResult<NotificationConfig>> getConfigPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String notifyType,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) String status) {
        return Result.success(notificationService.getConfigPage(current, size, notifyType, platform, status));
    }
    
    @Operation(summary = "根据ID查询通知配置")
    @GetMapping("/config/{id}")
    public Result<NotificationConfig> getConfigById(@PathVariable Long id) {
        return Result.success(notificationService.getConfigById(id));
    }
    
    @Operation(summary = "更新通知配置")
    @PutMapping("/config")
    public Result<Boolean> updateConfig(@RequestBody NotificationConfig config) {
        return Result.success(notificationService.updateConfig(config));
    }
    
    @Operation(summary = "分页查询通知记录")
    @GetMapping("/record/page")
    public Result<PageResult<NotificationRecord>> getRecordPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String notifyType,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String businessNo) {
        return Result.success(notificationService.getRecordPage(current, size, notifyType, platform, status, businessNo));
    }
}
