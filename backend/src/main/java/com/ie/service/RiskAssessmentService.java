package com.ie.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ie.common.BusinessException;
import com.ie.common.PageResult;
import com.ie.entity.*;
import com.ie.mapper.*;
import com.ie.utils.NoGenerator;
import com.ie.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class RiskAssessmentService {
    
    private final RiskAssessmentMapper assessmentMapper;
    private final ContractMapper contractMapper;
    private final ExchangeRateMapper rateMapper;
    private final ForeignExchangeLockMapper lockMapper;
    private final ExchangeRateAlertMapper alertMapper;
    private final NoGenerator noGenerator;
    
    private static final String TARGET_CURRENCY = "CNY";
    private static final String STATUS_ACTIVE = "ACTIVE";
    
    private static final BigDecimal RISK_SCORE_HIGH_THRESHOLD = BigDecimal.valueOf(70);
    private static final BigDecimal RISK_SCORE_MEDIUM_THRESHOLD = BigDecimal.valueOf(40);
    
    private static final BigDecimal LOCK_COST_DEFAULT_RATE = BigDecimal.valueOf(0.001);
    
    @Transactional
    public Map<String, Object> assessContractRisk(Long contractId) {
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        
        if (!"APPROVED".equals(contract.getStatus()) && !"CHANGE_PENDING".equals(contract.getStatus())) {
            throw new BusinessException("只有已审批状态的合同可以进行风险评估");
        }
        
        RiskAssessment assessment = new RiskAssessment();
        assessment.setAssessmentNo(noGenerator.generatePaymentNo());
        assessment.setAssessmentType("MANUAL");
        assessment.setContractId(contract.getId());
        assessment.setContractNo(contract.getContractNo());
        assessment.setContractName(contract.getContractName());
        assessment.setCurrency(contract.getCurrency());
        
        BigDecimal contractAmount = contract.getTotalAmount() != null ? contract.getTotalAmount() : BigDecimal.ZERO;
        assessment.setContractAmount(contractAmount);
        
        ExchangeRate latestRate = getLatestRate(contract.getCurrency());
        BigDecimal currentRate = latestRate != null && latestRate.getMiddleRate() != null 
                ? latestRate.getMiddleRate() : BigDecimal.ZERO;
        assessment.setCurrentRate(currentRate);
        
        if (currentRate.compareTo(BigDecimal.ZERO) > 0) {
            assessment.setContractAmountCny(contractAmount.multiply(currentRate));
        }
        
        BigDecimal receivedAmount = calculateReceivedAmount(contractId, contract.getCurrency());
        assessment.setReceivedAmount(receivedAmount);
        
        if (currentRate.compareTo(BigDecimal.ZERO) > 0) {
            assessment.setReceivedAmountCny(receivedAmount.multiply(currentRate));
        }
        
        BigDecimal remainingAmount = contractAmount.subtract(receivedAmount);
        if (remainingAmount.compareTo(BigDecimal.ZERO) < 0) {
            remainingAmount = BigDecimal.ZERO;
        }
        assessment.setRemainingAmount(remainingAmount);
        
        if (currentRate.compareTo(BigDecimal.ZERO) > 0) {
            assessment.setRemainingAmountCny(remainingAmount.multiply(currentRate));
        }
        
        BigDecimal contractRate = getContractRate(contract);
        assessment.setContractRate(contractRate);
        
        if (currentRate.compareTo(BigDecimal.ZERO) > 0 && contractRate.compareTo(BigDecimal.ZERO) > 0) {
            assessment.setRateDifference(currentRate.subtract(contractRate));
        }
        
        ForeignExchangeLock activeLock = getActiveLock(contractId, contract.getCurrency());
        if (activeLock != null) {
            assessment.setLockId(activeLock.getId());
            assessment.setLockNo(activeLock.getLockNo());
            assessment.setLockAmount(activeLock.getLockAmount());
            assessment.setLockRate(activeLock.getLockRate());
            
            BigDecimal lockCost = calculateLockCost(activeLock);
            assessment.setLockCost(lockCost);
        }
        
        BigDecimal unrealizedProfitLoss = calculateUnrealizedProfitLoss(
                remainingAmount, currentRate, contractRate, activeLock
        );
        assessment.setUnrealizedProfitLoss(unrealizedProfitLoss);
        assessment.setProfitLossType(unrealizedProfitLoss.compareTo(BigDecimal.ZERO) >= 0 ? "PROFIT" : "LOSS");
        
        BigDecimal riskScore = calculateRiskScore(
                remainingAmount, currentRate, contractRate, activeLock, latestRate, contract.getCurrency()
        );
        assessment.setRiskScore(riskScore);
        assessment.setRiskLevel(determineRiskLevel(riskScore));
        
        assessment.setAssessmentStatus("PENDING");
        assessment.setAssessmentResult(determineAssessmentResult(riskScore, assessment.getProfitLossType()));
        assessment.setSuggestAction(determineSuggestAction(assessment, contract, activeLock, latestRate));
        
        assessment.setHandler(SecurityUtils.getCurrentUserName());
        assessment.setHandlerId(SecurityUtils.getCurrentUserId());
        assessment.setHandleTime(LocalDateTime.now());
        
        assessmentMapper.insert(assessment);
        
        Map<String, Object> result = new HashMap<>();
        result.put("assessmentId", assessment.getId());
        result.put("assessmentNo", assessment.getAssessmentNo());
        result.put("contractNo", contract.getContractNo());
        result.put("contractName", contract.getContractName());
        result.put("currency", contract.getCurrency());
        
        result.put("contractAmount", contractAmount);
        result.put("contractAmountCny", assessment.getContractAmountCny());
        result.put("currentRate", currentRate);
        result.put("contractRate", contractRate);
        
        result.put("receivedAmount", receivedAmount);
        result.put("remainingAmount", remainingAmount);
        result.put("remainingAmountCny", assessment.getRemainingAmountCny());
        
        if (activeLock != null) {
            result.put("hasActiveLock", true);
            result.put("lockNo", activeLock.getLockNo());
            result.put("lockAmount", activeLock.getLockAmount());
            result.put("lockRate", activeLock.getLockRate());
            result.put("lockCost", assessment.getLockCost());
        } else {
            result.put("hasActiveLock", false);
        }
        
        result.put("unrealizedProfitLoss", unrealizedProfitLoss);
        result.put("profitLossType", assessment.getProfitLossType());
        
        result.put("riskScore", riskScore);
        result.put("riskLevel", assessment.getRiskLevel());
        result.put("riskLevelText", getRiskLevelText(assessment.getRiskLevel()));
        
        result.put("assessmentResult", assessment.getAssessmentResult());
        result.put("suggestAction", assessment.getSuggestAction());
        
        result.put("details", buildAssessmentDetails(assessment, contract, activeLock, latestRate));
        
        return result;
    }
    
    private ExchangeRate getLatestRate(String currency) {
        if (!StringUtils.hasText(currency)) {
            return null;
        }
        return rateMapper.selectOne(
                new LambdaQueryWrapper<ExchangeRate>()
                        .eq(ExchangeRate::getSourceCurrency, currency)
                        .eq(ExchangeRate::getTargetCurrency, TARGET_CURRENCY)
                        .eq(ExchangeRate::getStatus, STATUS_ACTIVE)
                        .orderByDesc(ExchangeRate::getRateTime)
                        .last("LIMIT 1"));
    }
    
    private BigDecimal getContractRate(Contract contract) {
        if (contract.getCostAmount() != null && contract.getCostAmount().compareTo(BigDecimal.ZERO) > 0
                && contract.getCostAmountCny() != null && contract.getCostAmountCny().compareTo(BigDecimal.ZERO) > 0) {
            return contract.getCostAmountCny().divide(contract.getCostAmount(), 6, RoundingMode.HALF_UP);
        }
        
        if (contract.getTotalAmount() != null && contract.getTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
            ExchangeRate latestRate = getLatestRate(contract.getCurrency());
            if (latestRate != null && latestRate.getMiddleRate() != null) {
                return latestRate.getMiddleRate();
            }
        }
        
        return BigDecimal.ZERO;
    }
    
    private BigDecimal calculateReceivedAmount(Long contractId, String currency) {
        return BigDecimal.ZERO;
    }
    
    private ForeignExchangeLock getActiveLock(Long contractId, String currency) {
        List<ForeignExchangeLock> locks = lockMapper.selectList(
                new LambdaQueryWrapper<ForeignExchangeLock>()
                        .eq(contractId != null, ForeignExchangeLock::getContractId, contractId)
                        .eq(ForeignExchangeLock::getCurrency, currency)
                        .in(ForeignExchangeLock::getStatus, Arrays.asList("APPROVED", "READY"))
                        .in(ForeignExchangeLock::getExecutionStatus, Arrays.asList("PENDING", "READY"))
                        .orderByDesc(ForeignExchangeLock::getCreateTime)
        );
        
        return locks.isEmpty() ? null : locks.get(0);
    }
    
    private BigDecimal calculateLockCost(ForeignExchangeLock lock) {
        if (lock == null || lock.getLockAmount() == null) {
            return BigDecimal.ZERO;
        }
        
        if (lock.getFeeAmount() != null && lock.getFeeAmount().compareTo(BigDecimal.ZERO) > 0) {
            return lock.getFeeAmount();
        }
        
        return lock.getLockAmount().multiply(LOCK_COST_DEFAULT_RATE);
    }
    
    private BigDecimal calculateUnrealizedProfitLoss(BigDecimal remainingAmount, 
            BigDecimal currentRate, BigDecimal contractRate, ForeignExchangeLock activeLock) {
        
        if (remainingAmount == null || remainingAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        if (currentRate == null || currentRate.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        if (contractRate == null || contractRate.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        if (activeLock != null && activeLock.getLockRate() != null 
                && activeLock.getLockAmount() != null) {
            
            BigDecimal lockedAmount = activeLock.getLockAmount();
            BigDecimal unlockedAmount = remainingAmount.subtract(lockedAmount);
            if (unlockedAmount.compareTo(BigDecimal.ZERO) < 0) {
                unlockedAmount = BigDecimal.ZERO;
                lockedAmount = remainingAmount;
            }
            
            BigDecimal lockedPL = lockedAmount.multiply(activeLock.getLockRate().subtract(contractRate));
            BigDecimal unlockedPL = unlockedAmount.multiply(currentRate.subtract(contractRate));
            
            return lockedPL.add(unlockedPL);
        }
        
        return remainingAmount.multiply(currentRate.subtract(contractRate));
    }
    
    private BigDecimal calculateRiskScore(BigDecimal remainingAmount, BigDecimal currentRate,
            BigDecimal contractRate, ForeignExchangeLock activeLock, 
            ExchangeRate latestRate, String currency) {
        
        BigDecimal score = BigDecimal.ZERO;
        
        if (remainingAmount == null || remainingAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal rateVolatility = BigDecimal.ZERO;
        if (latestRate != null && latestRate.getDailyChangePercent() != null) {
            rateVolatility = latestRate.getDailyChangePercent().abs();
        }
        
        BigDecimal volatilityScore = rateVolatility.multiply(BigDecimal.valueOf(10));
        if (volatilityScore.compareTo(BigDecimal.valueOf(30)) > 0) {
            volatilityScore = BigDecimal.valueOf(30);
        }
        score = score.add(volatilityScore);
        
        if (activeLock == null) {
            score = score.add(BigDecimal.valueOf(30));
        } else {
            BigDecimal lockCoverage = BigDecimal.ZERO;
            if (activeLock.getLockAmount() != null && remainingAmount.compareTo(BigDecimal.ZERO) > 0) {
                lockCoverage = activeLock.getLockAmount().divide(remainingAmount, 4, RoundingMode.HALF_UP);
                if (lockCoverage.compareTo(BigDecimal.ONE) >= 0) {
                    lockCoverage = BigDecimal.ONE;
                }
            }
            score = score.add(BigDecimal.valueOf(30).multiply(BigDecimal.ONE.subtract(lockCoverage)));
        }
        
        if (currentRate != null && contractRate != null 
                && currentRate.compareTo(BigDecimal.ZERO) > 0 
                && contractRate.compareTo(BigDecimal.ZERO) > 0) {
            
            BigDecimal rateDiffPercent = currentRate.subtract(contractRate)
                    .divide(contractRate, 6, RoundingMode.HALF_UP)
                    .abs().multiply(BigDecimal.valueOf(100));
            
            BigDecimal rateDiffScore = rateDiffPercent.multiply(BigDecimal.valueOf(2));
            if (rateDiffScore.compareTo(BigDecimal.valueOf(40)) > 0) {
                rateDiffScore = BigDecimal.valueOf(40);
            }
            score = score.add(rateDiffScore);
        }
        
        return score;
    }
    
    private String determineRiskLevel(BigDecimal riskScore) {
        if (riskScore == null) {
            return "LOW";
        }
        
        if (riskScore.compareTo(RISK_SCORE_HIGH_THRESHOLD) >= 0) {
            return "HIGH";
        } else if (riskScore.compareTo(RISK_SCORE_MEDIUM_THRESHOLD) >= 0) {
            return "MEDIUM";
        } else {
            return "LOW";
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
    
    private String determineAssessmentResult(BigDecimal riskScore, String profitLossType) {
        if ("HIGH".equals(determineRiskLevel(riskScore))) {
            return "PROFIT".equals(profitLossType) ? "HIGH_RISK_PROFIT" : "HIGH_RISK_LOSS";
        } else if ("MEDIUM".equals(determineRiskLevel(riskScore))) {
            return "PROFIT".equals(profitLossType) ? "MEDIUM_RISK_PROFIT" : "MEDIUM_RISK_LOSS";
        } else {
            return "PROFIT".equals(profitLossType) ? "LOW_RISK_PROFIT" : "LOW_RISK_LOSS";
        }
    }
    
    private String determineSuggestAction(RiskAssessment assessment, Contract contract,
            ForeignExchangeLock activeLock, ExchangeRate latestRate) {
        
        StringBuilder sb = new StringBuilder();
        
        String riskLevel = assessment.getRiskLevel();
        String profitLossType = assessment.getProfitLossType();
        BigDecimal remainingAmount = assessment.getRemainingAmount();
        BigDecimal unrealizedPL = assessment.getUnrealizedProfitLoss();
        
        if ("HIGH".equals(riskLevel)) {
            if (activeLock == null) {
                sb.append("【紧急建议】剩余未结算金额为 ").append(assessment.getCurrency()).append(" ").append(remainingAmount)
                  .append("，当前无锁汇保护，汇率风险较高。");
                
                if ("LOSS".equals(profitLossType)) {
                    sb.append(" 按当前汇率计算，预计亏损 ").append(TARGET_CURRENCY).append(" ").append(unrealizedPL.abs())
                      .append("。强烈建议立即评估锁汇方案，锁定汇率风险。");
                } else {
                    sb.append(" 按当前汇率计算，预计盈利 ").append(TARGET_CURRENCY).append(" ").append(unrealizedPL)
                      .append("。建议及时结汇或申请锁汇，锁定已有收益。");
                }
            } else {
                sb.append("【风险提示】汇率波动较大，当前有部分锁汇保护。");
                BigDecimal lockCoverage = activeLock.getLockAmount() != null 
                        ? activeLock.getLockAmount().divide(remainingAmount, 4, RoundingMode.HALF_UP) 
                        : BigDecimal.ZERO;
                if (lockCoverage.compareTo(BigDecimal.ONE) < 0) {
                    sb.append(" 锁汇覆盖率约 ").append(lockCoverage.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP))
                      .append("%，建议为剩余未锁定部分评估锁汇需求。");
                }
            }
        } else if ("MEDIUM".equals(riskLevel)) {
            if (activeLock == null) {
                sb.append("【建议关注】剩余未结算金额为 ").append(assessment.getCurrency()).append(" ").append(remainingAmount)
                  .append("，存在一定汇率风险。");
                
                if ("LOSS".equals(profitLossType)) {
                    sb.append(" 按当前汇率计算，预计亏损 ").append(TARGET_CURRENCY).append(" ").append(unrealizedPL.abs())
                      .append("。建议评估锁汇方案，避免亏损扩大。");
                } else {
                    sb.append(" 按当前汇率计算，预计盈利 ").append(TARGET_CURRENCY).append(" ").append(unrealizedPL)
                      .append("。可考虑部分结汇或申请锁汇。");
                }
            } else {
                sb.append("【正常状态】当前有锁汇保护，风险可控。建议持续关注汇率走势。");
            }
        } else {
            if (activeLock == null) {
                sb.append("【低风险状态】汇率相对稳定，风险较低。可继续关注汇率走势，暂无需紧急处理。");
            } else {
                sb.append("【安全状态】当前有锁汇保护，风险处于较低水平。");
            }
        }
        
        return sb.toString();
    }
    
    private Map<String, Object> buildAssessmentDetails(RiskAssessment assessment, 
            Contract contract, ForeignExchangeLock activeLock, ExchangeRate latestRate) {
        
        Map<String, Object> details = new HashMap<>();
        
        Map<String, Object> basicInfo = new HashMap<>();
        basicInfo.put("contractNo", contract.getContractNo());
        basicInfo.put("contractName", contract.getContractName());
        basicInfo.put("contractType", contract.getContractType());
        basicInfo.put("tradeType", contract.getTradeType());
        basicInfo.put("paymentMethod", contract.getPaymentMethod());
        basicInfo.put("currency", contract.getCurrency());
        details.put("basicInfo", basicInfo);
        
        Map<String, Object> amountInfo = new HashMap<>();
        amountInfo.put("totalAmount", assessment.getContractAmount());
        amountInfo.put("totalAmountCny", assessment.getContractAmountCny());
        amountInfo.put("receivedAmount", assessment.getReceivedAmount());
        amountInfo.put("receivedAmountCny", assessment.getReceivedAmountCny());
        amountInfo.put("remainingAmount", assessment.getRemainingAmount());
        amountInfo.put("remainingAmountCny", assessment.getRemainingAmountCny());
        details.put("amountInfo", amountInfo);
        
        Map<String, Object> rateInfo = new HashMap<>();
        rateInfo.put("currentRate", assessment.getCurrentRate());
        rateInfo.put("contractRate", assessment.getContractRate());
        rateInfo.put("rateDifference", assessment.getRateDifference());
        
        if (latestRate != null) {
            rateInfo.put("dailyChange", latestRate.getDailyChange());
            rateInfo.put("dailyChangePercent", latestRate.getDailyChangePercent());
            rateInfo.put("weeklyChangePercent", latestRate.getWeeklyChangePercent());
            rateInfo.put("monthlyChangePercent", latestRate.getMonthlyChangePercent());
            rateInfo.put("rateTime", latestRate.getRateTime());
        }
        details.put("rateInfo", rateInfo);
        
        if (activeLock != null) {
            Map<String, Object> lockInfo = new HashMap<>();
            lockInfo.put("lockNo", activeLock.getLockNo());
            lockInfo.put("lockType", activeLock.getLockType());
            lockInfo.put("lockDirection", activeLock.getLockDirection());
            lockInfo.put("lockAmount", activeLock.getLockAmount());
            lockInfo.put("lockRate", activeLock.getLockRate());
            lockInfo.put("marketRate", activeLock.getMarketRate());
            lockInfo.put("lockCost", assessment.getLockCost());
            lockInfo.put("startDate", activeLock.getStartDate());
            lockInfo.put("maturityDate", activeLock.getMaturityDate());
            lockInfo.put("status", activeLock.getStatus());
            lockInfo.put("executionStatus", activeLock.getExecutionStatus());
            
            if (assessment.getRemainingAmount() != null 
                    && assessment.getRemainingAmount().compareTo(BigDecimal.ZERO) > 0
                    && activeLock.getLockAmount() != null) {
                BigDecimal coverage = activeLock.getLockAmount()
                        .divide(assessment.getRemainingAmount(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(2, RoundingMode.HALF_UP);
                lockInfo.put("coveragePercent", coverage);
            }
            
            details.put("lockInfo", lockInfo);
        }
        
        Map<String, Object> profitLossInfo = new HashMap<>();
        profitLossInfo.put("unrealizedProfitLoss", assessment.getUnrealizedProfitLoss());
        profitLossInfo.put("profitLossType", assessment.getProfitLossType());
        profitLossInfo.put("profitLossTypeText", "PROFIT".equals(assessment.getProfitLossType()) ? "盈利" : "亏损");
        
        if (assessment.getContractAmount() != null 
                && assessment.getContractAmount().compareTo(BigDecimal.ZERO) > 0
                && assessment.getContractRate() != null
                && assessment.getContractRate().compareTo(BigDecimal.ZERO) > 0) {
            
            BigDecimal totalContractCny = assessment.getContractAmount().multiply(assessment.getContractRate());
            if (totalContractCny.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal profitLossPercent = assessment.getUnrealizedProfitLoss()
                        .abs()
                        .divide(totalContractCny, 6, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(4, RoundingMode.HALF_UP);
                profitLossInfo.put("profitLossPercent", profitLossPercent);
            }
        }
        
        details.put("profitLossInfo", profitLossInfo);
        
        return details;
    }
    
    public PageResult<RiskAssessment> getAssessmentPage(Long current, Long size,
            String contractNo, String riskLevel, String assessmentType, String assessmentStatus) {
        Page<RiskAssessment> page = new Page<>(current, size);
        
        LambdaQueryWrapper<RiskAssessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(contractNo), RiskAssessment::getContractNo, contractNo)
                .eq(StringUtils.hasText(riskLevel), RiskAssessment::getRiskLevel, riskLevel)
                .eq(StringUtils.hasText(assessmentType), RiskAssessment::getAssessmentType, assessmentType)
                .eq(StringUtils.hasText(assessmentStatus), RiskAssessment::getAssessmentStatus, assessmentStatus)
                .orderByDesc(RiskAssessment::getCreateTime);
        
        Page<RiskAssessment> result = assessmentMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public RiskAssessment getAssessmentById(Long id) {
        return assessmentMapper.selectById(id);
    }
    
    public List<RiskAssessment> getAssessmentsByContract(Long contractId) {
        return assessmentMapper.selectList(
                new LambdaQueryWrapper<RiskAssessment>()
                        .eq(RiskAssessment::getContractId, contractId)
                        .orderByDesc(RiskAssessment::getCreateTime)
        );
    }
    
    @Transactional
    public Map<String, Object> getContractRiskSummary(Long contractId) {
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        
        Map<String, Object> summary = new HashMap<>();
        
        summary.put("contractId", contract.getId());
        summary.put("contractNo", contract.getContractNo());
        summary.put("contractName", contract.getContractName());
        summary.put("currency", contract.getCurrency());
        summary.put("status", contract.getStatus());
        
        BigDecimal totalAmount = contract.getTotalAmount() != null ? contract.getTotalAmount() : BigDecimal.ZERO;
        summary.put("totalAmount", totalAmount);
        
        ExchangeRate latestRate = getLatestRate(contract.getCurrency());
        BigDecimal currentRate = latestRate != null && latestRate.getMiddleRate() != null 
                ? latestRate.getMiddleRate() : BigDecimal.ZERO;
        summary.put("currentRate", currentRate);
        
        if (currentRate.compareTo(BigDecimal.ZERO) > 0) {
            summary.put("totalAmountCny", totalAmount.multiply(currentRate));
        }
        
        ForeignExchangeLock activeLock = getActiveLock(contractId, contract.getCurrency());
        if (activeLock != null) {
            summary.put("hasActiveLock", true);
            summary.put("lockNo", activeLock.getLockNo());
            summary.put("lockAmount", activeLock.getLockAmount());
            summary.put("lockRate", activeLock.getLockRate());
            summary.put("lockStatus", activeLock.getStatus());
        } else {
            summary.put("hasActiveLock", false);
        }
        
        List<ExchangeRateAlert> pendingAlerts = alertMapper.selectList(
                new LambdaQueryWrapper<ExchangeRateAlert>()
                        .eq(ExchangeRateAlert::getContractId, contractId)
                        .eq(ExchangeRateAlert::getStatus, "TRIGGERED")
                        .orderByDesc(ExchangeRateAlert::getCreateTime)
        );
        summary.put("pendingAlerts", pendingAlerts);
        summary.put("pendingAlertCount", pendingAlerts.size());
        
        List<RiskAssessment> assessments = getAssessmentsByContract(contractId);
        if (!assessments.isEmpty()) {
            RiskAssessment latest = assessments.get(0);
            summary.put("latestAssessment", latest);
            summary.put("latestRiskScore", latest.getRiskScore());
            summary.put("latestRiskLevel", latest.getRiskLevel());
            summary.put("latestRiskLevelText", getRiskLevelText(latest.getRiskLevel()));
            summary.put("unrealizedProfitLoss", latest.getUnrealizedProfitLoss());
            summary.put("profitLossType", latest.getProfitLossType());
        }
        
        return summary;
    }
    
    public List<Map<String, Object>> getHighRiskContracts() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<Contract> contracts = contractMapper.selectList(
                new LambdaQueryWrapper<Contract>()
                        .in(Contract::getStatus, Arrays.asList("APPROVED", "CHANGE_PENDING"))
                        .orderByDesc(Contract::getCreateTime)
        );
        
        for (Contract contract : contracts) {
            try {
                Map<String, Object> summary = getContractRiskSummary(contract.getId());
                String riskLevel = (String) summary.get("latestRiskLevel");
                
                if ("HIGH".equals(riskLevel) || "MEDIUM".equals(riskLevel)) {
                    result.add(summary);
                }
            } catch (Exception e) {
                log.warn("计算合同风险时出错: {} - {}", contract.getContractNo(), e.getMessage());
            }
        }
        
        return result;
    }
}
