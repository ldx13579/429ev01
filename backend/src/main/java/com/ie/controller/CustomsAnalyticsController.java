package com.ie.controller;

import com.ie.common.PageResult;
import com.ie.common.Result;
import com.ie.entity.*;
import com.ie.service.CustomsAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "报关统计分析", description = "报关耗时统计、口岸热力图、时间线追踪")
@RestController
@RequestMapping("/api/customs/analytics")
@RequiredArgsConstructor
public class CustomsAnalyticsController {
    
    private final CustomsAnalyticsService analyticsService;
    
    @Operation(summary = "记录报关时间线事件")
    @PostMapping("/timeline/{declarationId}/{eventType}")
    public Result<Boolean> recordTimeline(
            @PathVariable Long declarationId,
            @PathVariable String eventType) {
        analyticsService.recordTimeline(declarationId, eventType);
        return Result.success(true);
    }
    
    @Operation(summary = "查询报关单时间线")
    @GetMapping("/timeline/{declarationId}")
    public Result<CustomsDeclarationTimeline> getTimeline(@PathVariable Long declarationId) {
        return Result.success(analyticsService.getTimeline(declarationId));
    }
    
    @Operation(summary = "获取口岸热力图数据")
    @GetMapping("/heatmap")
    public Result<List<Map<String, Object>>> getPortHeatmap(
            @RequestParam(required = false) String statPeriod) {
        return Result.success(analyticsService.getPortHeatmap(statPeriod));
    }
    
    @Operation(summary = "分页查询口岸统计")
    @GetMapping("/port/page")
    public Result<PageResult<CustomsPortStat>> getPortStatPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String customsCode,
            @RequestParam(required = false) String heatLevel) {
        return Result.success(analyticsService.getPortStatPage(current, size, customsCode, heatLevel));
    }
    
    @Operation(summary = "获取分析仪表盘")
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getAnalyticsDashboard() {
        return Result.success(analyticsService.getAnalyticsDashboard());
    }
    
    @Operation(summary = "更新口岸统计")
    @PostMapping("/port/update/{customsCode}")
    public Result<Boolean> updatePortStatistics(@PathVariable String customsCode) {
        analyticsService.updatePortStatistics(customsCode);
        return Result.success(true);
    }
}
