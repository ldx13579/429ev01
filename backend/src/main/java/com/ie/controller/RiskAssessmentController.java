package com.ie.controller;

import com.ie.common.PageResult;
import com.ie.common.Result;
import com.ie.entity.*;
import com.ie.service.RiskAssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "风险评估管理", description = "合同风险评估、预计损益计算、锁汇风险分析")
@RestController
@RequestMapping("/api/risk/assessment")
@RequiredArgsConstructor
public class RiskAssessmentController {
    
    private final RiskAssessmentService riskAssessmentService;
    
    @Operation(summary = "执行合同风险评估")
    @PostMapping("/assess/{contractId}")
    public Result<Map<String, Object>> assessContractRisk(@PathVariable Long contractId) {
        return Result.success(riskAssessmentService.assessContractRisk(contractId));
    }
    
    @Operation(summary = "分页查询风险评估记录")
    @GetMapping("/page")
    public Result<PageResult<RiskAssessment>> getAssessmentPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String contractNo,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(required = false) String assessmentType,
            @RequestParam(required = false) String assessmentStatus) {
        return Result.success(riskAssessmentService.getAssessmentPage(
                current, size, contractNo, riskLevel, assessmentType, assessmentStatus));
    }
    
    @Operation(summary = "根据ID查询风险评估详情")
    @GetMapping("/{id}")
    public Result<RiskAssessment> getAssessmentById(@PathVariable Long id) {
        return Result.success(riskAssessmentService.getAssessmentById(id));
    }
    
    @Operation(summary = "查询合同的风险评估历史")
    @GetMapping("/contract/{contractId}")
    public Result<List<RiskAssessment>> getAssessmentsByContract(@PathVariable Long contractId) {
        return Result.success(riskAssessmentService.getAssessmentsByContract(contractId));
    }
    
    @Operation(summary = "获取合同风险概览")
    @GetMapping("/summary/{contractId}")
    public Result<Map<String, Object>> getContractRiskSummary(@PathVariable Long contractId) {
        return Result.success(riskAssessmentService.getContractRiskSummary(contractId));
    }
    
    @Operation(summary = "获取高风险合同列表")
    @GetMapping("/high-risk")
    public Result<List<Map<String, Object>>> getHighRiskContracts() {
        return Result.success(riskAssessmentService.getHighRiskContracts());
    }
}
