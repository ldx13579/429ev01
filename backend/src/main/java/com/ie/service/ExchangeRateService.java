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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ExchangeRateService {
    
    private final ExchangeRateMapper rateMapper;
    private final ExchangeRateConfigMapper configMapper;
    private final ExchangeRateAlertMapper alertMapper;
    private final ForeignExchangeLockMapper lockMapper;
    private final ContractMapper contractMapper;
    private final NoGenerator noGenerator;
    
    private static final String TARGET_CURRENCY = "CNY";
    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_TRIGGERED = "TRIGGERED";
    private static final String STATUS_HANDLED = "HANDLED";
    
    @Transactional
    public ExchangeRate saveRate(String sourceCurrency, BigDecimal buyRate, 
            BigDecimal sellRate, BigDecimal middleRate, String dataSource) {
        ExchangeRate rate = new ExchangeRate();
        rate.setSourceCurrency(sourceCurrency);
        rate.setTargetCurrency(TARGET_CURRENCY);
        rate.setCurrencyPair(sourceCurrency + "/" + TARGET_CURRENCY);
        rate.setBuyRate(buyRate);
        rate.setSellRate(sellRate);
        rate.setMiddleRate(middleRate);
        rate.setRateTime(LocalDateTime.now());
        rate.setRateDate(LocalDate.now());
        rate.setDataSource(dataSource);
        rate.setStatus(STATUS_ACTIVE);
        
        ExchangeRate previousRate = rateMapper.selectOne(
                new LambdaQueryWrapper<ExchangeRate>()
                        .eq(ExchangeRate::getSourceCurrency, sourceCurrency)
                        .eq(ExchangeRate::getTargetCurrency, TARGET_CURRENCY)
                        .eq(ExchangeRate::getStatus, STATUS_ACTIVE)
                        .orderByDesc(ExchangeRate::getRateTime)
                        .last("LIMIT 1"));
        
        if (previousRate != null && middleRate != null) {
            BigDecimal change = middleRate.subtract(previousRate.getMiddleRate());
            rate.setDailyChange(change);
            rate.setDailyChangePercent(change.divide(previousRate.getMiddleRate(), 6, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)));
        } else {
            rate.setDailyChange(BigDecimal.ZERO);
            rate.setDailyChangePercent(BigDecimal.ZERO);
        }
        
        rateMapper.insert(rate);
        
        checkRateThresholds(rate, previousRate);
        
        return rate;
    }
    
    @Transactional
    public void checkRateThresholds(ExchangeRate currentRate, ExchangeRate previousRate) {
        if (currentRate == null || currentRate.getDailyChangePercent() == null) {
            return;
        }
        
        ExchangeRateConfig config = configMapper.selectOne(
                new LambdaQueryWrapper<ExchangeRateConfig>()
                        .eq(ExchangeRateConfig::getCurrency, currentRate.getSourceCurrency())
                        .eq(ExchangeRateConfig::getStatus, STATUS_ACTIVE));
        
        if (config == null) {
            return;
        }
        
        BigDecimal changePercent = currentRate.getDailyChangePercent().abs();
        String alertLevel = null;
        String alertType = null;
        
        if (config.getCriticalThresholdPercent() != null && 
            changePercent.compareTo(config.getCriticalThresholdPercent()) >= 0) {
            alertLevel = "CRITICAL";
            alertType = "CRITICAL_WARNING";
        } else if (config.getWarningThresholdPercent() != null && 
                   changePercent.compareTo(config.getWarningThresholdPercent()) >= 0) {
            alertLevel = "WARNING";
            alertType = "RATE_WARNING";
        }
        
        if (alertLevel == null && config.getTargetRate() != null) {
            BigDecimal currentRateValue = currentRate.getMiddleRate();
            BigDecimal targetRate = config.getTargetRate();
            BigDecimal minRate = config.getAcceptableRangeMin();
            BigDecimal maxRate = config.getAcceptableRangeMax();
            
            if (minRate != null && currentRateValue.compareTo(minRate) < 0) {
                alertLevel = "WARNING";
                alertType = "BELOW_MIN_RATE";
            } else if (maxRate != null && currentRateValue.compareTo(maxRate) > 0) {
                alertLevel = "WARNING";
                alertType = "ABOVE_MAX_RATE";
            }
        }
        
        if (alertLevel != null) {
            checkAndCreateAlerts(currentRate, previousRate, config, alertLevel, alertType, changePercent);
        }
    }
    
    @Transactional
    public void checkAndCreateAlerts(ExchangeRate currentRate, ExchangeRate previousRate, 
            ExchangeRateConfig config, String alertLevel, String alertType, BigDecimal changePercent) {
        List<Contract> contracts = contractMapper.selectList(
                new LambdaQueryWrapper<Contract>()
                        .eq(Contract::getCurrency, currentRate.getSourceCurrency())
                        .in(Contract::getStatus, Arrays.asList("APPROVED", "CHANGE_PENDING"))
                        .ne(Contract::getTotalAmount, BigDecimal.ZERO));
        
        for (Contract contract : contracts) {
            ExchangeRateAlert existAlert = alertMapper.selectOne(
                    new LambdaQueryWrapper<ExchangeRateAlert>()
                            .eq(ExchangeRateAlert::getContractId, contract.getId())
                            .eq(ExchangeRateAlert::getStatus, STATUS_TRIGGERED)
                            .last("LIMIT 1"));
            
            if (existAlert != null) {
                continue;
            }
            
            ExchangeRateAlert alert = new ExchangeRateAlert();
            alert.setCurrency(currentRate.getSourceCurrency());
            alert.setCurrencyName(config.getCurrencyName());
            alert.setAlertType(alertType);
            alert.setAlertLevel(alertLevel);
            alert.setCurrentRate(currentRate.getMiddleRate());
            alert.setPreviousRate(previousRate != null ? previousRate.getMiddleRate() : null);
            alert.setChangeAmount(currentRate.getDailyChange());
            alert.setChangePercent(changePercent);
            alert.setThreshold("WARNING".equals(alertLevel) ? 
                    config.getWarningThresholdPercent() : config.getCriticalThresholdPercent());
            
            if ("BELOW_MIN_RATE".equals(alertType) || "ABOVE_MAX_RATE".equals(alertType)) {
                alert.setThreshold("目标范围: " + config.getAcceptableRangeMin() + " ~ " + config.getAcceptableRangeMax());
            }
            
            alert.setTriggerCondition(changePercent + "%");
            alert.setContractId(contract.getId());
            alert.setContractNo(contract.getContractNo());
            alert.setContractName(contract.getContractName());
            alert.setContractAmount(contract.getTotalAmount());
            
            String message = buildAlertMessage(alert, contract, currentRate, previousRate);
            alert.setMessage(message);
            alert.setSuggestAction("建议评估是否需要发起锁汇申请，锁定汇率风险");
            alert.setStatus(STATUS_TRIGGERED);
            
            alertMapper.insert(alert);
        }
    }
    
    private String buildAlertMessage(ExchangeRateAlert alert, Contract contract, 
            ExchangeRate currentRate, ExchangeRate previousRate) {
        StringBuilder message = new StringBuilder();
        
        message.append("汇率波动提醒：").append(alert.getCurrency()).append("(").append(alert.getCurrencyName()).append(")");
        message.append(" 当前汇率: ").append(currentRate.getMiddleRate());
        
        if (previousRate != null) {
            message.append("，较上一周期变化: ").append(alert.getChangePercent()).append("%");
        }
        
        message.append("。关联合同: ").append(contract.getContractNo()).append("(").append(contract.getContractName()).append(")");
        message.append("，合同金额: ").append(alert.getCurrency()).append(" ").append(contract.getTotalAmount());
        
        return message.toString();
    }
    
    public ExchangeRate getLatestRate(String sourceCurrency) {
        return rateMapper.selectOne(
                new LambdaQueryWrapper<ExchangeRate>()
                        .eq(ExchangeRate::getSourceCurrency, sourceCurrency)
                        .eq(ExchangeRate::getTargetCurrency, TARGET_CURRENCY)
                        .eq(ExchangeRate::getStatus, STATUS_ACTIVE)
                        .orderByDesc(ExchangeRate::getRateTime)
                        .last("LIMIT 1"));
    }
    
    public List<ExchangeRate> getRateHistory(String sourceCurrency, int days) {
        LocalDate startDate = LocalDate.now().minusDays(days);
        return rateMapper.selectList(
                new LambdaQueryWrapper<ExchangeRate>()
                        .eq(ExchangeRate::getSourceCurrency, sourceCurrency)
                        .eq(ExchangeRate::getTargetCurrency, TARGET_CURRENCY)
                        .ge(ExchangeRate::getRateDate, startDate)
                        .orderByDesc(ExchangeRate::getRateDate));
    }
    
    public PageResult<ExchangeRateConfig> getConfigPage(Long current, Long size, String currency) {
        Page<ExchangeRateConfig> page = new Page<>(current, size);
        
        LambdaQueryWrapper<ExchangeRateConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(currency), ExchangeRateConfig::getCurrency, currency)
                .eq(ExchangeRateConfig::getStatus, STATUS_ACTIVE)
                .orderByAsc(ExchangeRateConfig::getCurrency);
        
        Page<ExchangeRateConfig> result = configMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    @Transactional
    public Long createConfig(ExchangeRateConfig config) {
        config.setStatus(STATUS_ACTIVE);
        configMapper.insert(config);
        return config.getId();
    }
    
    @Transactional
    public boolean updateConfig(ExchangeRateConfig config) {
        ExchangeRateConfig existConfig = configMapper.selectById(config.getId());
        if (existConfig == null) {
            throw new BusinessException("配置不存在");
        }
        configMapper.updateById(config);
        return true;
    }
    
    public PageResult<ExchangeRateAlert> getAlertPage(Long current, Long size,
            String currency, String alertLevel, String status) {
        Page<ExchangeRateAlert> page = new Page<>(current, size);
        
        LambdaQueryWrapper<ExchangeRateAlert> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(currency), ExchangeRateAlert::getCurrency, currency)
                .eq(StringUtils.hasText(alertLevel), ExchangeRateAlert::getAlertLevel, alertLevel)
                .eq(StringUtils.hasText(status), ExchangeRateAlert::getStatus, status)
                .orderByDesc(ExchangeRateAlert::getCreateTime);
        
        Page<ExchangeRateAlert> result = alertMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public ExchangeRateAlert getAlertById(Long id) {
        return alertMapper.selectById(id);
    }
    
    @Transactional
    public boolean handleAlert(Long id, String handleRemark) {
        ExchangeRateAlert alert = alertMapper.selectById(id);
        if (alert == null) {
            throw new BusinessException("提醒不存在");
        }
        
        if (!STATUS_TRIGGERED.equals(alert.getStatus())) {
            throw new BusinessException("该提醒已处理");
        }
        
        alert.setStatus(STATUS_HANDLED);
        alert.setHandlerId(SecurityUtils.getCurrentUserId());
        alert.setHandlerName(SecurityUtils.getCurrentUserName());
        alert.setHandleTime(LocalDateTime.now());
        alert.setHandleRemark(handleRemark);
        
        alertMapper.updateById(alert);
        return true;
    }
    
    @Transactional
    public Long createLockRequest(ForeignExchangeLock lock) {
        lock.setLockNo(noGenerator.generatePaymentNo());
        lock.setStatus("PENDING_APPROVAL");
        lock.setExecutionStatus("PENDING");
        lock.setInitiator(SecurityUtils.getCurrentUserName());
        lock.setInitiatorId(SecurityUtils.getCurrentUserId());
        lock.setApplyTime(LocalDateTime.now());
        
        lockMapper.insert(lock);
        return lock.getId();
    }
    
    public PageResult<ForeignExchangeLock> getLockPage(Long current, Long size,
            String currency, String lockType, String status) {
        Page<ForeignExchangeLock> page = new Page<>(current, size);
        
        LambdaQueryWrapper<ForeignExchangeLock> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(currency), ForeignExchangeLock::getCurrency, currency)
                .eq(StringUtils.hasText(lockType), ForeignExchangeLock::getLockType, lockType)
                .eq(StringUtils.hasText(status), ForeignExchangeLock::getStatus, status)
                .orderByDesc(ForeignExchangeLock::getCreateTime);
        
        Page<ForeignExchangeLock> result = lockMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public ForeignExchangeLock getLockById(Long id) {
        return lockMapper.selectById(id);
    }
    
    @Transactional
    public boolean approveLock(Long id, Boolean approved, String approveRemark) {
        ForeignExchangeLock lock = lockMapper.selectById(id);
        if (lock == null) {
            throw new BusinessException("锁汇申请不存在");
        }
        
        if (!"PENDING_APPROVAL".equals(lock.getStatus())) {
            throw new BusinessException("该申请已处理");
        }
        
        lock.setStatus(approved ? "APPROVED" : "REJECTED");
        lock.setApprover(SecurityUtils.getCurrentUserName());
        lock.setApproverId(SecurityUtils.getCurrentUserId());
        lock.setApproveTime(LocalDateTime.now());
        lock.setApproveRemark(approveRemark);
        
        if (approved) {
            lock.setExecutionStatus("READY");
        }
        
        lockMapper.updateById(lock);
        return true;
    }
    
    @Transactional
    public boolean executeLock(Long id, BigDecimal finalRate, BigDecimal settleAmount) {
        ForeignExchangeLock lock = lockMapper.selectById(id);
        if (lock == null) {
            throw new BusinessException("锁汇申请不存在");
        }
        
        if (!"APPROVED".equals(lock.getStatus()) || !"READY".equals(lock.getExecutionStatus())) {
            throw new BusinessException("该申请不能执行");
        }
        
        lock.setFinalRate(finalRate);
        lock.setExecuteTime(LocalDateTime.now());
        lock.setSettleAmount(settleAmount);
        lock.setExecutionStatus("EXECUTED");
        
        if (lock.getMarketRate() != null && lock.getLockRate() != null) {
            BigDecimal rateDiff = lock.getLockRate().subtract(lock.getMarketRate());
            BigDecimal profitLoss = rateDiff.multiply(lock.getLockAmount());
            lock.setProfitLoss(profitLoss);
            lock.setProfitLossType(profitLoss.compareTo(BigDecimal.ZERO) >= 0 ? "PROFIT" : "LOSS");
        }
        
        lockMapper.updateById(lock);
        return true;
    }
    
    public Map<String, Object> getRateDashboard() {
        Map<String, Object> result = new HashMap<>();
        
        List<ExchangeRateConfig> configs = configMapper.selectList(
                new LambdaQueryWrapper<ExchangeRateConfig>()
                        .eq(ExchangeRateConfig::getStatus, STATUS_ACTIVE));
        
        List<Map<String, Object>> rateList = new ArrayList<>();
        for (ExchangeRateConfig config : configs) {
            ExchangeRate rate = getLatestRate(config.getCurrency());
            if (rate != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("currency", config.getCurrency());
                item.put("currencyName", config.getCurrencyName());
                item.put("middleRate", rate.getMiddleRate());
                item.put("buyRate", rate.getBuyRate());
                item.put("sellRate", rate.getSellRate());
                item.put("dailyChange", rate.getDailyChange());
                item.put("dailyChangePercent", rate.getDailyChangePercent());
                item.put("warningThreshold", config.getWarningThresholdPercent());
                item.put("criticalThreshold", config.getCriticalThresholdPercent());
                
                boolean hasWarning = rate.getDailyChangePercent() != null &&
                        rate.getDailyChangePercent().abs().compareTo(config.getWarningThresholdPercent()) >= 0;
                item.put("hasWarning", hasWarning);
                
                rateList.add(item);
            }
        }
        result.put("rates", rateList);
        
        Long pendingAlerts = alertMapper.selectCount(
                new LambdaQueryWrapper<ExchangeRateAlert>()
                        .eq(ExchangeRateAlert::getStatus, STATUS_TRIGGERED));
        result.put("pendingAlerts", pendingAlerts);
        
        Long pendingLocks = lockMapper.selectCount(
                new LambdaQueryWrapper<ForeignExchangeLock>()
                        .eq(ForeignExchangeLock::getStatus, "PENDING_APPROVAL"));
        result.put("pendingLocks", pendingLocks);
        
        return result;
    }
}
