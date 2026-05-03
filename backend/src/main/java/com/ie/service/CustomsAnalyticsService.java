package com.ie.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ie.common.BusinessException;
import com.ie.common.PageResult;
import com.ie.entity.*;
import com.ie.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CustomsAnalyticsService {
    
    private final CustomsDeclarationMapper declarationMapper;
    private final CustomsDeclarationTimelineMapper timelineMapper;
    private final CustomsPortStatMapper portStatMapper;
    private final ContractMapper contractMapper;
    
    private static final long STANDARD_SUBMIT_HOURS = 4;
    private static final long STANDARD_INSPECTION_HOURS = 24;
    private static final long STANDARD_REVIEW_HOURS = 8;
    private static final long STANDARD_TOTAL_HOURS = 48;
    
    private static final double GREEN_THRESHOLD = 1.0;
    private static final double YELLOW_THRESHOLD = 1.5;
    private static final double RED_THRESHOLD = 2.0;
    
    @Transactional
    public void recordTimeline(Long declarationId, String eventType) {
        CustomsDeclaration declaration = declarationMapper.selectById(declarationId);
        if (declaration == null) {
            throw new BusinessException("报关单不存在");
        }
        
        CustomsDeclarationTimeline timeline = timelineMapper.selectOne(
                new LambdaQueryWrapper<CustomsDeclarationTimeline>()
                        .eq(CustomsDeclarationTimeline::getDeclarationId, declarationId));
        
        if (timeline == null) {
            timeline = new CustomsDeclarationTimeline();
            timeline.setDeclarationId(declarationId);
            timeline.setDeclarationNo(declaration.getDeclarationNo());
            timeline.setCustomsCode(declaration.getCustomsCode());
            timeline.setCustomsName(declaration.getCustomsName());
            timeline.setStatus("IN_PROGRESS");
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        switch (eventType.toUpperCase()) {
            case "SUBMIT":
                timeline.setSubmitTime(now);
                break;
            case "INSPECTION_START":
                timeline.setInspectionStartTime(now);
                timeline.setInspectionType("NORMAL");
                break;
            case "INSPECTION_END":
                timeline.setInspectionEndTime(now);
                if (timeline.getInspectionStartTime() != null) {
                    Duration duration = Duration.between(timeline.getInspectionStartTime(), now);
                    timeline.setInspectionDuration(duration.toMinutes());
                }
                timeline.setInspectionResult("PASSED");
                break;
            case "REVIEW_START":
                timeline.setReviewStartTime(now);
                break;
            case "REVIEW_END":
                timeline.setReviewEndTime(now);
                if (timeline.getReviewStartTime() != null) {
                    Duration duration = Duration.between(timeline.getReviewStartTime(), now);
                    timeline.setReviewDuration(duration.toMinutes());
                }
                break;
            case "RELEASE":
                timeline.setReleaseTime(now);
                if (timeline.getSubmitTime() != null) {
                    Duration totalDuration = Duration.between(timeline.getSubmitTime(), now);
                    timeline.setTotalDuration(totalDuration.toMinutes());
                    long submitDuration = totalDuration.toMinutes();
                    if (timeline.getInspectionDuration() != null) {
                        submitDuration -= timeline.getInspectionDuration();
                    }
                    if (timeline.getReviewDuration() != null) {
                        submitDuration -= timeline.getReviewDuration();
                    }
                    timeline.setSubmitDuration(submitDuration);
                }
                timeline.setStatus("COMPLETED");
                break;
            default:
                throw new BusinessException("未知的事件类型: " + eventType);
        }
        
        if (timeline.getId() != null) {
            timelineMapper.updateById(timeline);
        } else {
            timelineMapper.insert(timeline);
        }
        
        if ("RELEASE".equals(eventType.toUpperCase())) {
            updatePortStatistics(declaration.getCustomsCode());
        }
    }
    
    @Transactional
    public void updatePortStatistics(String customsCode) {
        LocalDate statDate = LocalDate.now();
        String statPeriod = statDate.withDayOfMonth(1).toString() + "~" + statDate.toString();
        
        List<CustomsDeclarationTimeline> timelines = timelineMapper.selectList(
                new LambdaQueryWrapper<CustomsDeclarationTimeline>()
                        .eq(CustomsDeclarationTimeline::getCustomsCode, customsCode)
                        .eq(CustomsDeclarationTimeline::getStatus, "COMPLETED"));
        
        if (timelines.isEmpty()) {
            return;
        }
        
        int totalCount = timelines.size();
        int inspectionCount = 0;
        int rejectedCount = 0;
        
        List<Long> submitDurations = new ArrayList<>();
        List<Long> inspectionDurations = new ArrayList<>();
        List<Long> reviewDurations = new ArrayList<>();
        List<Long> totalDurations = new ArrayList<>();
        
        for (CustomsDeclarationTimeline t : timelines) {
            if (t.getSubmitDuration() != null && t.getSubmitDuration() > 0) {
                submitDurations.add(t.getSubmitDuration());
            }
            if (t.getInspectionDuration() != null && t.getInspectionDuration() > 0) {
                inspectionDurations.add(t.getInspectionDuration());
                inspectionCount++;
            }
            if (t.getReviewDuration() != null && t.getReviewDuration() > 0) {
                reviewDurations.add(t.getReviewDuration());
            }
            if (t.getTotalDuration() != null && t.getTotalDuration() > 0) {
                totalDurations.add(t.getTotalDuration());
            }
        }
        
        CustomsPortStat stat = portStatMapper.selectOne(
                new LambdaQueryWrapper<CustomsPortStat>()
                        .eq(CustomsPortStat::getCustomsCode, customsCode)
                        .eq(CustomsPortStat::getStatDate, statDate));
        
        if (stat == null) {
            stat = new CustomsPortStat();
            stat.setCustomsCode(customsCode);
            
            CustomsDeclarationTimeline sample = timelines.get(0);
            stat.setCustomsName(sample.getCustomsName());
        }
        
        stat.setStatDate(statDate);
        stat.setStatPeriod(statPeriod);
        
        stat.setTotalDeclarations(totalCount);
        stat.setReleasedCount(totalCount);
        stat.setInspectionCount(inspectionCount);
        stat.setRejectedCount(rejectedCount);
        
        stat.setAvgSubmitDuration(calculateAverage(submitDurations));
        stat.setAvgInspectionDuration(calculateAverage(inspectionDurations));
        stat.setAvgReviewDuration(calculateAverage(reviewDurations));
        stat.setAvgTotalDuration(calculateAverage(totalDurations));
        
        stat.setMaxSubmitDuration(submitDurations.isEmpty() ? BigDecimal.ZERO : 
                BigDecimal.valueOf(Collections.max(submitDurations)));
        stat.setMaxInspectionDuration(inspectionDurations.isEmpty() ? BigDecimal.ZERO : 
                BigDecimal.valueOf(Collections.max(inspectionDurations)));
        stat.setMaxTotalDuration(totalDurations.isEmpty() ? BigDecimal.ZERO : 
                BigDecimal.valueOf(Collections.max(totalDurations)));
        
        if (totalCount > 0) {
            stat.setInspectionRate(BigDecimal.valueOf(inspectionCount)
                    .divide(BigDecimal.valueOf(totalCount), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)));
            stat.setRejectionRate(BigDecimal.ZERO);
        } else {
            stat.setInspectionRate(BigDecimal.ZERO);
            stat.setRejectionRate(BigDecimal.ZERO);
        }
        
        BigDecimal avgTotalHours = stat.getAvgTotalDuration().divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        double ratio = avgTotalHours.doubleValue() / STANDARD_TOTAL_HOURS;
        
        if (ratio <= GREEN_THRESHOLD) {
            stat.setHeatLevel("GREEN");
            stat.setHeatColor("#52c41a");
            stat.setEfficiencyScore(BigDecimal.valueOf(90));
        } else if (ratio <= YELLOW_THRESHOLD) {
            stat.setHeatLevel("YELLOW");
            stat.setHeatColor("#faad14");
            stat.setEfficiencyScore(BigDecimal.valueOf(60));
        } else {
            stat.setHeatLevel("RED");
            stat.setHeatColor("#ff4d4f");
            stat.setEfficiencyScore(BigDecimal.valueOf(30));
        }
        
        if (stat.getId() != null) {
            portStatMapper.updateById(stat);
        } else {
            portStatMapper.insert(stat);
        }
    }
    
    private BigDecimal calculateAverage(List<Long> values) {
        if (values.isEmpty()) {
            return BigDecimal.ZERO;
        }
        long sum = values.stream().mapToLong(Long::longValue).sum();
        return BigDecimal.valueOf(sum).divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
    }
    
    public List<Map<String, Object>> getPortHeatmap(String statPeriod) {
        LambdaQueryWrapper<CustomsPortStat> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(statPeriod)) {
            wrapper.eq(CustomsPortStat::getStatPeriod, statPeriod);
        }
        
        List<CustomsPortStat> stats = portStatMapper.selectList(
                wrapper.orderByDesc(CustomsPortStat::getAvgTotalDuration));
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (CustomsPortStat stat : stats) {
            Map<String, Object> item = new HashMap<>();
            item.put("customsCode", stat.getCustomsCode());
            item.put("customsName", stat.getCustomsName());
            item.put("heatLevel", stat.getHeatLevel());
            item.put("heatColor", stat.getHeatColor());
            item.put("efficiencyScore", stat.getEfficiencyScore());
            
            Map<String, Object> metrics = new HashMap<>();
            metrics.put("totalDeclarations", stat.getTotalDeclarations());
            metrics.put("inspectionCount", stat.getInspectionCount());
            metrics.put("inspectionRate", stat.getInspectionRate());
            metrics.put("avgSubmitHours", stat.getAvgSubmitDuration().divide(
                    BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP));
            metrics.put("avgInspectionHours", stat.getAvgInspectionDuration().divide(
                    BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP));
            metrics.put("avgTotalHours", stat.getAvgTotalDuration().divide(
                    BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP));
            metrics.put("maxTotalHours", stat.getMaxTotalDuration().divide(
                    BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP));
            
            item.put("metrics", metrics);
            
            Map<String, Object> heatBar = new HashMap<>();
            heatBar.put("greenThreshold", GREEN_THRESHOLD * STANDARD_TOTAL_HOURS);
            heatBar.put("yellowThreshold", YELLOW_THRESHOLD * STANDARD_TOTAL_HOURS);
            heatBar.put("redThreshold", RED_THRESHOLD * STANDARD_TOTAL_HOURS);
            heatBar.put("currentHours", stat.getAvgTotalDuration().divide(
                    BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP));
            
            item.put("heatBar", heatBar);
            
            result.add(item);
        }
        
        return result;
    }
    
    public CustomsDeclarationTimeline getTimeline(Long declarationId) {
        CustomsDeclarationTimeline timeline = timelineMapper.selectOne(
                new LambdaQueryWrapper<CustomsDeclarationTimeline>()
                        .eq(CustomsDeclarationTimeline::getDeclarationId, declarationId));
        
        if (timeline == null) {
            throw new BusinessException("时间线记录不存在");
        }
        
        return timeline;
    }
    
    public PageResult<CustomsPortStat> getPortStatPage(Long current, Long size, String customsCode, String heatLevel) {
        Page<CustomsPortStat> page = new Page<>(current, size);
        
        LambdaQueryWrapper<CustomsPortStat> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(customsCode), CustomsPortStat::getCustomsCode, customsCode)
                .eq(StringUtils.hasText(heatLevel), CustomsPortStat::getHeatLevel, heatLevel)
                .orderByDesc(CustomsPortStat::getStatDate, CustomsPortStat::getAvgTotalDuration);
        
        Page<CustomsPortStat> result = portStatMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public Map<String, Object> getAnalyticsDashboard() {
        Map<String, Object> result = new HashMap<>();
        
        LocalDate statDate = LocalDate.now();
        
        List<CustomsPortStat> stats = portStatMapper.selectList(
                new LambdaQueryWrapper<CustomsPortStat>()
                        .eq(CustomsPortStat::getStatDate, statDate)
                        .orderByDesc(CustomsPortStat::getAvgTotalDuration));
        
        Map<String, Object> heatSummary = new HashMap<>();
        int greenCount = 0, yellowCount = 0, redCount = 0;
        
        for (CustomsPortStat stat : stats) {
            if ("GREEN".equals(stat.getHeatLevel())) greenCount++;
            else if ("YELLOW".equals(stat.getHeatLevel())) yellowCount++;
            else if ("RED".equals(stat.getHeatLevel())) redCount++;
        }
        
        heatSummary.put("green", greenCount);
        heatSummary.put("yellow", yellowCount);
        heatSummary.put("red", redCount);
        heatSummary.put("total", stats.size());
        
        result.put("heatSummary", heatSummary);
        
        if (!stats.isEmpty()) {
            result.put("fastestPort", stats.stream()
                    .min(Comparator.comparing(CustomsPortStat::getAvgTotalDuration))
                    .map(s -> Map.of("customsName", s.getCustomsName(), "avgHours", 
                            s.getAvgTotalDuration().divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP)))
                    .orElse(null));
            
            result.put("slowestPort", stats.stream()
                    .max(Comparator.comparing(CustomsPortStat::getAvgTotalDuration))
                    .map(s -> Map.of("customsName", s.getCustomsName(), "avgHours", 
                            s.getAvgTotalDuration().divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP)))
                    .orElse(null));
        }
        
        return result;
    }
}
