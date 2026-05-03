package com.ie.controller;

import com.ie.common.PageResult;
import com.ie.common.Result;
import com.ie.entity.*;
import com.ie.service.RegulationRiskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "法规库与风险扫描", description = "出口国法规库、HS编码规则、敏感词管理、报关风险扫描")
@RestController
@RequestMapping("/api/regulation")
@RequiredArgsConstructor
public class RegulationRiskController {
    
    private final RegulationRiskService regulationRiskService;
    
    @Operation(summary = "分页查询出口国法规库")
    @GetMapping("/country/page")
    public Result<PageResult<RegulationCountry>> getCountryPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String countryCode,
            @RequestParam(required = false) String countryName,
            @RequestParam(required = false) String warningLevel) {
        return Result.success(regulationRiskService.getCountryPage(
                current, size, countryCode, countryName, warningLevel));
    }
    
    @Operation(summary = "根据ID查询国家法规")
    @GetMapping("/country/{id}")
    public Result<RegulationCountry> getCountryById(@PathVariable Long id) {
        return Result.success(regulationRiskService.getCountryById(id));
    }
    
    @Operation(summary = "创建国家法规")
    @PostMapping("/country")
    public Result<Long> createCountry(@RequestBody RegulationCountry country) {
        return Result.success("创建成功", regulationRiskService.createCountry(country));
    }
    
    @Operation(summary = "分页查询HS编码规则")
    @GetMapping("/hs-rule/page")
    public Result<PageResult<RegulationHsRule>> getHsRulePage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long countryId,
            @RequestParam(required = false) String hsCode,
            @RequestParam(required = false) String ruleType,
            @RequestParam(required = false) String riskLevel) {
        return Result.success(regulationRiskService.getHsRulePage(
                current, size, countryId, hsCode, ruleType, riskLevel));
    }
    
    @Operation(summary = "创建HS编码规则")
    @PostMapping("/hs-rule")
    public Result<Long> createHsRule(@RequestBody RegulationHsRule rule) {
        return Result.success("创建成功", regulationRiskService.createHsRule(rule));
    }
    
    @Operation(summary = "分页查询敏感词")
    @GetMapping("/sensitive-word/page")
    public Result<PageResult<RegulationSensitiveWord>> getSensitiveWordPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long countryId,
            @RequestParam(required = false) String wordType,
            @RequestParam(required = false) String sensitiveWord,
            @RequestParam(required = false) String riskLevel) {
        return Result.success(regulationRiskService.getSensitiveWordPage(
                current, size, countryId, wordType, sensitiveWord, riskLevel));
    }
    
    @Operation(summary = "创建敏感词")
    @PostMapping("/sensitive-word")
    public Result<Long> createSensitiveWord(@RequestBody RegulationSensitiveWord word) {
        return Result.success("创建成功", regulationRiskService.createSensitiveWord(word));
    }
    
    @Operation(summary = "扫描报关单风险")
    @PostMapping("/scan/{declarationId}")
    public Result<Map<String, Object>> scanDeclarationRisk(@PathVariable Long declarationId) {
        return Result.success(regulationRiskService.scanDeclarationRisk(declarationId));
    }
    
    @Operation(summary = "根据ID查询风险扫描记录")
    @GetMapping("/scan/{scanId}")
    public Result<DeclarationRiskScan> getRiskScanById(@PathVariable Long scanId) {
        return Result.success(regulationRiskService.getRiskScanById(scanId));
    }
    
    @Operation(summary = "查询风险扫描明细")
    @GetMapping("/scan/{scanId}/details")
    public Result<List<DeclarationRiskDetail>> getRiskDetails(@PathVariable Long scanId) {
        return Result.success(regulationRiskService.getRiskDetails(scanId));
    }
    
    @Operation(summary = "忽略风险项")
    @PostMapping("/detail/{detailId}/ignore")
    public Result<Boolean> ignoreRisk(
            @PathVariable Long detailId,
            @RequestParam(required = false) String reason) {
        return Result.success(regulationRiskService.ignoreRisk(detailId, reason));
    }
    
    @Operation(summary = "标记风险项已修改")
    @PostMapping("/detail/{detailId}/modified")
    public Result<Boolean> markModified(
            @PathVariable Long detailId,
            @RequestParam(required = false) String modifiedContent) {
        return Result.success(regulationRiskService.markModified(detailId, modifiedContent));
    }
    
    @Operation(summary = "分页查询风险扫描记录")
    @GetMapping("/scan/page")
    public Result<PageResult<DeclarationRiskScan>> getRiskScanPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String declarationNo,
            @RequestParam(required = false) String resultStatus) {
        return Result.success(regulationRiskService.getRiskScanPage(
                current, size, declarationNo, resultStatus));
    }
}
