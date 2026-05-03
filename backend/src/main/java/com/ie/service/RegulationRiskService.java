package com.ie.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ie.common.BusinessException;
import com.ie.common.PageResult;
import com.ie.entity.*;
import com.ie.mapper.*;
import com.ie.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class RegulationRiskService {
    
    private final RegulationCountryMapper countryMapper;
    private final RegulationHsRuleMapper hsRuleMapper;
    private final RegulationSensitiveWordMapper sensitiveWordMapper;
    private final DeclarationRiskScanMapper riskScanMapper;
    private final DeclarationRiskDetailMapper riskDetailMapper;
    private final CustomsDeclarationMapper declarationMapper;
    private final DeclarationGoodsMapper declarationGoodsMapper;
    private final ContractMapper contractMapper;
    
    public PageResult<RegulationCountry> getCountryPage(Long current, Long size, 
            String countryCode, String countryName, String warningLevel) {
        Page<RegulationCountry> page = new Page<>(current, size);
        
        LambdaQueryWrapper<RegulationCountry> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(countryCode), RegulationCountry::getCountryCode, countryCode)
                .like(StringUtils.hasText(countryName), RegulationCountry::getCountryName, countryName)
                .eq(StringUtils.hasText(warningLevel), RegulationCountry::getWarningLevel, warningLevel)
                .eq(RegulationCountry::getStatus, "ACTIVE")
                .orderByAsc(RegulationCountry::getRegion);
        
        Page<RegulationCountry> result = countryMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public RegulationCountry getCountryById(Long id) {
        return countryMapper.selectById(id);
    }
    
    @Transactional
    public Long createCountry(RegulationCountry country) {
        country.setStatus("ACTIVE");
        countryMapper.insert(country);
        return country.getId();
    }
    
    public PageResult<RegulationHsRule> getHsRulePage(Long current, Long size,
            Long countryId, String hsCode, String ruleType, String riskLevel) {
        Page<RegulationHsRule> page = new Page<>(current, size);
        
        LambdaQueryWrapper<RegulationHsRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(countryId != null, RegulationHsRule::getCountryId, countryId)
                .like(StringUtils.hasText(hsCode), RegulationHsRule::getHsCode, hsCode)
                .eq(StringUtils.hasText(ruleType), RegulationHsRule::getRuleType, ruleType)
                .eq(StringUtils.hasText(riskLevel), RegulationHsRule::getRiskLevel, riskLevel)
                .eq(RegulationHsRule::getStatus, "ACTIVE")
                .orderByAsc(RegulationHsRule::getHsCode);
        
        Page<RegulationHsRule> result = hsRuleMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    @Transactional
    public Long createHsRule(RegulationHsRule rule) {
        rule.setStatus("ACTIVE");
        hsRuleMapper.insert(rule);
        return rule.getId();
    }
    
    public PageResult<RegulationSensitiveWord> getSensitiveWordPage(Long current, Long size,
            Long countryId, String wordType, String sensitiveWord, String riskLevel) {
        Page<RegulationSensitiveWord> page = new Page<>(current, size);
        
        LambdaQueryWrapper<RegulationSensitiveWord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(countryId != null, RegulationSensitiveWord::getCountryId, countryId)
                .eq(StringUtils.hasText(wordType), RegulationSensitiveWord::getWordType, wordType)
                .like(StringUtils.hasText(sensitiveWord), RegulationSensitiveWord::getSensitiveWord, sensitiveWord)
                .eq(StringUtils.hasText(riskLevel), RegulationSensitiveWord::getRiskLevel, riskLevel)
                .eq(RegulationSensitiveWord::getStatus, "ACTIVE");
        
        Page<RegulationSensitiveWord> result = sensitiveWordMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    @Transactional
    public Long createSensitiveWord(RegulationSensitiveWord word) {
        word.setStatus("ACTIVE");
        sensitiveWordMapper.insert(word);
        return word.getId();
    }
    
    @Transactional
    public Map<String, Object> scanDeclarationRisk(Long declarationId) {
        CustomsDeclaration declaration = declarationMapper.selectById(declarationId);
        if (declaration == null) {
            throw new BusinessException("报关单不存在");
        }
        
        Contract contract = null;
        String destinationCountry = null;
        Long countryId = null;
        
        if (declaration.getContractId() != null) {
            contract = contractMapper.selectById(declaration.getContractId());
            if (contract != null) {
                destinationCountry = contract.getDeliveryPlace();
            }
        }
        
        if (!StringUtils.hasText(destinationCountry)) {
            destinationCountry = declaration.getDestinationPort();
        }
        
        if (StringUtils.hasText(destinationCountry)) {
            RegulationCountry country = countryMapper.selectOne(
                    new LambdaQueryWrapper<RegulationCountry>()
                            .like(RegulationCountry::getCountryName, destinationCountry)
                            .eq(RegulationCountry::getStatus, "ACTIVE")
                            .last("LIMIT 1"));
            if (country != null) {
                countryId = country.getId();
                destinationCountry = country.getCountryName();
            }
        }
        
        DeclarationRiskScan scan = new DeclarationRiskScan();
        scan.setDeclarationId(declarationId);
        scan.setDeclarationNo(declaration.getDeclarationNo());
        scan.setContractNo(contract != null ? contract.getContractNo() : null);
        scan.setDestinationCountry(destinationCountry);
        scan.setCountryId(countryId);
        scan.setCountryName(destinationCountry);
        scan.setScanStatus("IN_PROGRESS");
        scan.setScannedBy(SecurityUtils.getCurrentUserName());
        scan.setScannedById(SecurityUtils.getCurrentUserId());
        riskScanMapper.insert(scan);
        
        List<DeclarationRiskDetail> risks = new ArrayList<>();
        
        if (countryId != null) {
            List<DeclarationGoods> goodsList = declarationGoodsMapper.selectList(
                    new LambdaQueryWrapper<DeclarationGoods>()
                            .eq(DeclarationGoods::getDeclarationId, declarationId));
            
            for (DeclarationGoods goods : goodsList) {
                List<RegulationHsRule> hsRules = hsRuleMapper.selectList(
                        new LambdaQueryWrapper<RegulationHsRule>()
                                .eq(RegulationHsRule::getCountryId, countryId)
                                .and(w -> w
                                        .eq(RegulationHsRule::getHsCode, goods.getHsCode())
                                        .or()
                                        .like(RegulationHsRule::getHsCodeStart, goods.getHsCode().substring(0, Math.min(4, goods.getHsCode().length())))
                                )
                                .eq(RegulationHsRule::getStatus, "ACTIVE"));
                
                for (RegulationHsRule rule : hsRules) {
                    DeclarationRiskDetail detail = new DeclarationRiskDetail();
                    detail.setScanId(scan.getId());
                    detail.setDeclarationId(declarationId);
                    detail.setDeclarationNo(declaration.getDeclarationNo());
                    detail.setRiskType("HS_RULE");
                    detail.setRiskSource("REGULATION");
                    detail.setRiskLevel(rule.getRiskLevel());
                    detail.setRuleType(rule.getRuleType());
                    detail.setRuleId(rule.getId());
                    detail.setRuleName(rule.getRuleName());
                    detail.setHsCode(goods.getHsCode());
                    detail.setGoodsName(goods.getGoodsName());
                    detail.setRiskDescription(rule.getRuleDescription() + "：" + rule.getRequirementContent());
                    detail.setSuggestAction(rule.getSuggestAction());
                    detail.setIsIgnored("N");
                    detail.setIsModified("N");
                    risks.add(detail);
                }
            }
        }
        
        if (countryId != null) {
            List<RegulationSensitiveWord> sensitiveWords = sensitiveWordMapper.selectList(
                    new LambdaQueryWrapper<RegulationSensitiveWord>()
                            .eq(RegulationSensitiveWord::getCountryId, countryId)
                            .eq(RegulationSensitiveWord::getStatus, "ACTIVE"));
            
            String contentToScan = buildContentToScan(declaration, contract);
            
            for (RegulationSensitiveWord word : sensitiveWords) {
                List<String> matches = findMatches(word, contentToScan);
                
                for (String match : matches) {
                    DeclarationRiskDetail detail = new DeclarationRiskDetail();
                    detail.setScanId(scan.getId());
                    detail.setDeclarationId(declarationId);
                    detail.setDeclarationNo(declaration.getDeclarationNo());
                    detail.setRiskType("SENSITIVE_WORD");
                    detail.setRiskSource("REGULATION");
                    detail.setRiskLevel(word.getRiskLevel());
                    detail.setSensitiveWord(word.getSensitiveWord());
                    detail.setMatchedContent(match);
                    detail.setMatchLocation(word.getMatchScope());
                    detail.setRiskDescription(word.getRiskDescription());
                    detail.setSuggestAction(word.getSuggestAction());
                    detail.setSuggestReplacement(word.getSuggestReplacement());
                    detail.setIsIgnored("N");
                    detail.setIsModified("N");
                    risks.add(detail);
                }
            }
        }
        
        int highRisks = 0, mediumRisks = 0, lowRisks = 0;
        for (DeclarationRiskDetail detail : risks) {
            riskDetailMapper.insert(detail);
            
            switch (detail.getRiskLevel()) {
                case "HIGH":
                    highRisks++;
                    break;
                case "MEDIUM":
                    mediumRisks++;
                    break;
                case "LOW":
                    lowRisks++;
                    break;
            }
        }
        
        scan.setTotalRisks(risks.size());
        scan.setHighRisks(highRisks);
        scan.setMediumRisks(mediumRisks);
        scan.setLowRisks(lowRisks);
        scan.setScanStatus("COMPLETED");
        
        if (highRisks > 0) {
            scan.setResultStatus("BLOCKED");
            scan.setSuggestAction("建议立即修改，存在高风险项");
        } else if (mediumRisks > 0) {
            scan.setResultStatus("WARNING");
            scan.setSuggestAction("建议检查后再提交，存在中风险项");
        } else if (lowRisks > 0) {
            scan.setResultStatus("CAUTION");
            scan.setSuggestAction("存在低风险项，建议确认后提交");
        } else {
            scan.setResultStatus("PASSED");
            scan.setSuggestAction("无风险，可以提交");
        }
        
        riskScanMapper.updateById(scan);
        
        Map<String, Object> result = new HashMap<>();
        result.put("scanId", scan.getId());
        result.put("totalRisks", risks.size());
        result.put("highRisks", highRisks);
        result.put("mediumRisks", mediumRisks);
        result.put("lowRisks", lowRisks);
        result.put("resultStatus", scan.getResultStatus());
        result.put("suggestAction", scan.getSuggestAction());
        result.put("risks", risks);
        
        return result;
    }
    
    private String buildContentToScan(CustomsDeclaration declaration, Contract contract) {
        StringBuilder content = new StringBuilder();
        
        if (contract != null) {
            content.append(contract.getContractName()).append(" ");
            content.append(contract.getPartyA()).append(" ");
            content.append(contract.getPartyB()).append(" ");
            content.append(contract.getDeliveryPlace()).append(" ");
            content.append(contract.getRemark()).append(" ");
        }
        
        if (declaration != null) {
            content.append(declaration.getConsignee()).append(" ");
            content.append(declaration.getConsignor()).append(" ");
            content.append(declaration.getLoadingPort()).append(" ");
            content.append(declaration.getUnloadingPort()).append(" ");
            content.append(declaration.getDestinationPort()).append(" ");
            content.append(declaration.getRemark()).append(" ");
        }
        
        return content.toString();
    }
    
    private List<String> findMatches(RegulationSensitiveWord word, String content) {
        List<String> matches = new ArrayList<>();
        
        if (StringUtils.hasText(word.getRegexPattern())) {
            try {
                Pattern pattern = Pattern.compile(word.getRegexPattern(), Pattern.CASE_INSENSITIVE);
                Matcher matcher = pattern.matcher(content);
                while (matcher.find()) {
                    matches.add(matcher.group());
                }
            } catch (Exception e) {
            }
        }
        
        if (matches.isEmpty() && StringUtils.hasText(word.getSensitiveWord())) {
            if (content.toLowerCase().contains(word.getSensitiveWord().toLowerCase())) {
                matches.add(word.getSensitiveWord());
            }
        }
        
        if (matches.isEmpty() && StringUtils.hasText(word.getSensitiveWordEn())) {
            if (content.toLowerCase().contains(word.getSensitiveWordEn().toLowerCase())) {
                matches.add(word.getSensitiveWordEn());
            }
        }
        
        return matches;
    }
    
    public DeclarationRiskScan getRiskScanById(Long scanId) {
        return riskScanMapper.selectById(scanId);
    }
    
    public List<DeclarationRiskDetail> getRiskDetails(Long scanId) {
        return riskDetailMapper.selectList(
                new LambdaQueryWrapper<DeclarationRiskDetail>()
                        .eq(DeclarationRiskDetail::getScanId, scanId)
                        .orderByAsc(DeclarationRiskDetail::getId));
    }
    
    @Transactional
    public boolean ignoreRisk(Long detailId, String reason) {
        DeclarationRiskDetail detail = riskDetailMapper.selectById(detailId);
        if (detail == null) {
            throw new BusinessException("风险项不存在");
        }
        
        detail.setIsIgnored("Y");
        detail.setIgnoreReason(reason);
        detail.setHandler(SecurityUtils.getCurrentUserName());
        detail.setHandlerId(SecurityUtils.getCurrentUserId());
        
        riskDetailMapper.updateById(detail);
        
        updateScanSummary(detail.getScanId());
        
        return true;
    }
    
    @Transactional
    public boolean markModified(Long detailId, String modifiedContent) {
        DeclarationRiskDetail detail = riskDetailMapper.selectById(detailId);
        if (detail == null) {
            throw new BusinessException("风险项不存在");
        }
        
        detail.setIsModified("Y");
        detail.setModifiedContent(modifiedContent);
        detail.setHandler(SecurityUtils.getCurrentUserName());
        detail.setHandlerId(SecurityUtils.getCurrentUserId());
        
        riskDetailMapper.updateById(detail);
        
        return true;
    }
    
    private void updateScanSummary(Long scanId) {
        List<DeclarationRiskDetail> details = riskDetailMapper.selectList(
                new LambdaQueryWrapper<DeclarationRiskDetail>()
                        .eq(DeclarationRiskDetail::getScanId, scanId)
                        .eq(DeclarationRiskDetail::getIsIgnored, "N"));
        
        DeclarationRiskScan scan = riskScanMapper.selectById(scanId);
        if (scan == null) return;
        
        int highRisks = 0, mediumRisks = 0, lowRisks = 0;
        for (DeclarationRiskDetail detail : details) {
            switch (detail.getRiskLevel()) {
                case "HIGH":
                    highRisks++;
                    break;
                case "MEDIUM":
                    mediumRisks++;
                    break;
                case "LOW":
                    lowRisks++;
                    break;
            }
        }
        
        scan.setHighRisks(highRisks);
        scan.setMediumRisks(mediumRisks);
        scan.setLowRisks(lowRisks);
        
        if (highRisks > 0) {
            scan.setResultStatus("BLOCKED");
        } else if (mediumRisks > 0) {
            scan.setResultStatus("WARNING");
        } else if (lowRisks > 0) {
            scan.setResultStatus("CAUTION");
        } else {
            scan.setResultStatus("PASSED");
        }
        
        riskScanMapper.updateById(scan);
    }
    
    public PageResult<DeclarationRiskScan> getRiskScanPage(Long current, Long size,
            String declarationNo, String resultStatus) {
        Page<DeclarationRiskScan> page = new Page<>(current, size);
        
        LambdaQueryWrapper<DeclarationRiskScan> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(declarationNo), DeclarationRiskScan::getDeclarationNo, declarationNo)
                .eq(StringUtils.hasText(resultStatus), DeclarationRiskScan::getResultStatus, resultStatus)
                .orderByDesc(DeclarationRiskScan::getCreateTime);
        
        Page<DeclarationRiskScan> result = riskScanMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
}
