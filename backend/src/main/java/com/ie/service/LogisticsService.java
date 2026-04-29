package com.ie.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ie.common.BusinessException;
import com.ie.common.PageResult;
import com.ie.entity.LogisticsAlert;
import com.ie.entity.LogisticsNode;
import com.ie.entity.LogisticsShipment;
import com.ie.mapper.LogisticsAlertMapper;
import com.ie.mapper.LogisticsNodeMapper;
import com.ie.mapper.LogisticsShipmentMapper;
import com.ie.utils.NoGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LogisticsService {
    
    private final LogisticsShipmentMapper shipmentMapper;
    private final LogisticsNodeMapper nodeMapper;
    private final LogisticsAlertMapper alertMapper;
    private final NoGenerator noGenerator;
    
    public PageResult<LogisticsShipment> getShipmentPage(Long current, Long size, String shipmentNo,
                                                           String contractNo, String transportMode, String status) {
        Page<LogisticsShipment> page = new Page<>(current, size);
        
        LambdaQueryWrapper<LogisticsShipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(shipmentNo), LogisticsShipment::getShipmentNo, shipmentNo)
                .like(StringUtils.hasText(contractNo), LogisticsShipment::getContractNo, contractNo)
                .eq(StringUtils.hasText(transportMode), LogisticsShipment::getTransportMode, transportMode)
                .eq(StringUtils.hasText(status), LogisticsShipment::getStatus, status)
                .orderByDesc(LogisticsShipment::getCreateTime);
        
        Page<LogisticsShipment> result = shipmentMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public LogisticsShipment getShipmentById(Long id) {
        LogisticsShipment shipment = shipmentMapper.selectById(id);
        if (shipment == null) {
            throw new BusinessException("物流单不存在");
        }
        return shipment;
    }
    
    public List<LogisticsNode> getShipmentNodes(Long shipmentId) {
        return nodeMapper.selectList(new LambdaQueryWrapper<LogisticsNode>()
                .eq(LogisticsNode::getShipmentId, shipmentId)
                .orderByAsc(LogisticsNode::getSort));
    }
    
    public List<LogisticsAlert> getShipmentAlerts(Long shipmentId) {
        return alertMapper.selectList(new LambdaQueryWrapper<LogisticsAlert>()
                .eq(LogisticsAlert::getShipmentId, shipmentId)
                .orderByDesc(LogisticsAlert::getAlertTime));
    }
    
    @Transactional
    public Long createShipment(LogisticsShipment shipment) {
        shipment.setShipmentNo(noGenerator.generateShipmentNo());
        shipment.setStatus("PENDING");
        shipment.setHasAlert(false);
        shipmentMapper.insert(shipment);
        return shipment.getId();
    }
    
    @Transactional
    public boolean updateShipment(LogisticsShipment shipment) {
        LogisticsShipment existShipment = shipmentMapper.selectById(shipment.getId());
        if (existShipment == null) {
            throw new BusinessException("物流单不存在");
        }
        
        if ("COMPLETED".equals(existShipment.getStatus())) {
            throw new BusinessException("已完成的物流单不能修改");
        }
        
        shipmentMapper.updateById(shipment);
        checkDelay(shipment.getId());
        
        return true;
    }
    
    @Transactional
    public Long addNode(LogisticsNode node) {
        LogisticsShipment shipment = shipmentMapper.selectById(node.getShipmentId());
        if (shipment == null) {
            throw new BusinessException("物流单不存在");
        }
        
        Integer maxSort = nodeMapper.selectOne(new LambdaQueryWrapper<LogisticsNode>()
                .eq(LogisticsNode::getShipmentId, node.getShipmentId())
                .orderByDesc(LogisticsNode::getSort)
                .last("LIMIT 1")) != null ? 
                nodeMapper.selectOne(new LambdaQueryWrapper<LogisticsNode>()
                        .eq(LogisticsNode::getShipmentId, node.getShipmentId())
                        .orderByDesc(LogisticsNode::getSort)
                        .last("LIMIT 1")).getSort() : 0;
        
        node.setSort(maxSort + 1);
        node.setStatus("PENDING");
        nodeMapper.insert(node);
        
        return node.getId();
    }
    
    @Transactional
    public boolean updateNodeStatus(Long nodeId, String status, LocalDateTime actualTime, String operator, String remark) {
        LogisticsNode node = nodeMapper.selectById(nodeId);
        if (node == null) {
            throw new BusinessException("节点不存在");
        }
        
        node.setStatus(status);
        node.setActualTime(actualTime != null ? actualTime : LocalDateTime.now());
        node.setOperator(operator);
        node.setRemark(remark);
        nodeMapper.updateById(node);
        
        updateShipmentStatusFromNode(node.getShipmentId());
        
        return true;
    }
    
    private void updateShipmentStatusFromNode(Long shipmentId) {
        List<LogisticsNode> nodes = nodeMapper.selectList(new LambdaQueryWrapper<LogisticsNode>()
                .eq(LogisticsNode::getShipmentId, shipmentId)
                .orderByAsc(LogisticsNode::getSort));
        
        if (nodes.isEmpty()) {
            return;
        }
        
        LogisticsShipment shipment = shipmentMapper.selectById(shipmentId);
        if (shipment == null) {
            return;
        }
        
        LogisticsNode lastNode = nodes.get(nodes.size() - 1);
        
        if ("COMPLETED".equals(lastNode.getStatus())) {
            shipment.setStatus("COMPLETED");
            shipment.setActualArrivalDate(LocalDate.from(lastNode.getActualTime()));
        } else if ("IN_PROGRESS".equals(lastNode.getStatus())) {
            shipment.setStatus("IN_TRANSIT");
            shipment.setCurrentLocation(lastNode.getLocation());
        } else {
            shipment.setStatus("PENDING");
        }
        
        shipmentMapper.updateById(shipment);
    }
    
    private void checkDelay(Long shipmentId) {
        LogisticsShipment shipment = shipmentMapper.selectById(shipmentId);
        if (shipment == null) {
            return;
        }
        
        LocalDate estimatedArrival = shipment.getEstimatedArrivalDate();
        if (estimatedArrival == null) {
            return;
        }
        
        LocalDate today = LocalDate.now();
        long daysBetween = ChronoUnit.DAYS.between(today, estimatedArrival);
        
        if (daysBetween < 0) {
            int delayDays = (int) Math.abs(daysBetween);
            shipment.setDelayDays(delayDays);
            shipment.setHasAlert(true);
            shipment.setAlertType("DELAY");
            shipmentMapper.updateById(shipment);
            
            createAlert(shipmentId, "DELAY", "HIGH", "物流延误预警", 
                    "预计到达日期为 " + estimatedArrival + "，现已延误 " + delayDays + " 天");
        } else if (daysBetween <= 2 && daysBetween >= 0) {
            createAlert(shipmentId, "ARRIVAL_SOON", "MEDIUM", "即将到达提醒", 
                    "预计 " + daysBetween + " 天后到达目的地");
        }
    }
    
    private void createAlert(Long shipmentId, String alertType, String alertLevel, 
                             String alertTitle, String alertContent) {
        LogisticsAlert existingAlert = alertMapper.selectOne(new LambdaQueryWrapper<LogisticsAlert>()
                .eq(LogisticsAlert::getShipmentId, shipmentId)
                .eq(LogisticsAlert::getAlertType, alertType)
                .eq(LogisticsAlert::getStatus, "PENDING"));
        
        if (existingAlert != null) {
            return;
        }
        
        LogisticsShipment shipment = shipmentMapper.selectById(shipmentId);
        
        LogisticsAlert alert = new LogisticsAlert();
        alert.setShipmentId(shipmentId);
        alert.setShipmentNo(shipment != null ? shipment.getShipmentNo() : null);
        alert.setAlertType(alertType);
        alert.setAlertLevel(alertLevel);
        alert.setAlertTitle(alertTitle);
        alert.setAlertContent(alertContent);
        alert.setAlertTime(LocalDateTime.now());
        alert.setStatus("PENDING");
        alertMapper.insert(alert);
    }
    
    @Transactional
    public boolean handleAlert(Long alertId, Long handlerId, String handlerName, String handleRemark) {
        LogisticsAlert alert = alertMapper.selectById(alertId);
        if (alert == null) {
            throw new BusinessException("预警不存在");
        }
        
        alert.setStatus("HANDLED");
        alert.setHandlerId(handlerId);
        alert.setHandlerName(handlerName);
        alert.setHandleTime(LocalDateTime.now());
        alert.setHandleRemark(handleRemark);
        alertMapper.updateById(alert);
        
        return true;
    }
    
    public PageResult<LogisticsAlert> getAlertPage(Long current, Long size, String status, String alertLevel) {
        Page<LogisticsAlert> page = new Page<>(current, size);
        
        LambdaQueryWrapper<LogisticsAlert> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(status), LogisticsAlert::getStatus, status)
                .eq(StringUtils.hasText(alertLevel), LogisticsAlert::getAlertLevel, alertLevel)
                .orderByDesc(LogisticsAlert::getAlertTime);
        
        Page<LogisticsAlert> result = alertMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
}
