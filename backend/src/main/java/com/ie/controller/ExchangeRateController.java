package com.ie.controller;

import com.ie.common.PageResult;
import com.ie.common.Result;
import com.ie.entity.*;
import com.ie.service.ExchangeRateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Tag(name = "汇率管理", description = "实时汇率、汇率监控、锁汇申请")
@RestController
@RequestMapping("/api/exchange")
@RequiredArgsConstructor
public class ExchangeRateController {
    
    private final ExchangeRateService rateService;
    
    @Operation(summary = "保存汇率数据")
    @PostMapping("/rate")
    public Result<ExchangeRate> saveRate(
            @RequestParam String sourceCurrency,
            @RequestParam BigDecimal buyRate,
            @RequestParam BigDecimal sellRate,
            @RequestParam BigDecimal middleRate,
            @RequestParam(required = false, defaultValue = "MANUAL") String dataSource) {
        return Result.success(rateService.saveRate(sourceCurrency, buyRate, sellRate, middleRate, dataSource));
    }
    
    @Operation(summary = "获取最新汇率")
    @GetMapping("/rate/latest/{currency}")
    public Result<ExchangeRate> getLatestRate(@PathVariable String currency) {
        return Result.success(rateService.getLatestRate(currency));
    }
    
    @Operation(summary = "获取汇率历史")
    @GetMapping("/rate/history/{currency}")
    public Result<List<ExchangeRate>> getRateHistory(
            @PathVariable String currency,
            @RequestParam(defaultValue = "30") int days) {
        return Result.success(rateService.getRateHistory(currency, days));
    }
    
    @Operation(summary = "分页查询汇率配置")
    @GetMapping("/config/page")
    public Result<PageResult<ExchangeRateConfig>> getConfigPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String currency) {
        return Result.success(rateService.getConfigPage(current, size, currency));
    }
    
    @Operation(summary = "创建汇率监控配置")
    @PostMapping("/config")
    public Result<Long> createConfig(@RequestBody ExchangeRateConfig config) {
        return Result.success("创建成功", rateService.createConfig(config));
    }
    
    @Operation(summary = "更新汇率监控配置")
    @PutMapping("/config")
    public Result<Boolean> updateConfig(@RequestBody ExchangeRateConfig config) {
        return Result.success(rateService.updateConfig(config));
    }
    
    @Operation(summary = "分页查询汇率提醒")
    @GetMapping("/alert/page")
    public Result<PageResult<ExchangeRateAlert>> getAlertPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String currency,
            @RequestParam(required = false) String alertLevel,
            @RequestParam(required = false) String status) {
        return Result.success(rateService.getAlertPage(current, size, currency, alertLevel, status));
    }
    
    @Operation(summary = "根据ID查询汇率提醒")
    @GetMapping("/alert/{id}")
    public Result<ExchangeRateAlert> getAlertById(@PathVariable Long id) {
        return Result.success(rateService.getAlertById(id));
    }
    
    @Operation(summary = "处理汇率提醒")
    @PostMapping("/alert/{id}/handle")
    public Result<Boolean> handleAlert(
            @PathVariable Long id,
            @RequestParam(required = false) String handleRemark) {
        return Result.success(rateService.handleAlert(id, handleRemark));
    }
    
    @Operation(summary = "创建锁汇申请")
    @PostMapping("/lock")
    public Result<Long> createLockRequest(@RequestBody ForeignExchangeLock lock) {
        return Result.success("创建成功", rateService.createLockRequest(lock));
    }
    
    @Operation(summary = "分页查询锁汇申请")
    @GetMapping("/lock/page")
    public Result<PageResult<ForeignExchangeLock>> getLockPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String currency,
            @RequestParam(required = false) String lockType,
            @RequestParam(required = false) String status) {
        return Result.success(rateService.getLockPage(current, size, currency, lockType, status));
    }
    
    @Operation(summary = "根据ID查询锁汇申请")
    @GetMapping("/lock/{id}")
    public Result<ForeignExchangeLock> getLockById(@PathVariable Long id) {
        return Result.success(rateService.getLockById(id));
    }
    
    @Operation(summary = "审批锁汇申请")
    @PostMapping("/lock/{id}/approve")
    public Result<Boolean> approveLock(
            @PathVariable Long id,
            @RequestParam Boolean approved,
            @RequestParam(required = false) String approveRemark) {
        return Result.success(rateService.approveLock(id, approved, approveRemark));
    }
    
    @Operation(summary = "执行锁汇")
    @PostMapping("/lock/{id}/execute")
    public Result<Boolean> executeLock(
            @PathVariable Long id,
            @RequestParam BigDecimal finalRate,
            @RequestParam(required = false) BigDecimal settleAmount) {
        return Result.success(rateService.executeLock(id, finalRate, settleAmount));
    }
    
    @Operation(summary = "获取汇率仪表盘")
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getRateDashboard() {
        return Result.success(rateService.getRateDashboard());
    }
}
