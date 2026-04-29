package com.ie.controller;

import com.ie.common.PageResult;
import com.ie.common.Result;
import com.ie.entity.LogisticsAlert;
import com.ie.entity.LogisticsNode;
import com.ie.entity.LogisticsShipment;
import com.ie.service.LogisticsService;
import com.ie.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Tag(name = "物流跟踪", description = "物流单创建、节点跟踪、预警管理等接口")
@RestController
@RequestMapping("/api/logistics")
@RequiredArgsConstructor
public class LogisticsController {
    
    private final LogisticsService logisticsService;
    
    @Operation(summary = "分页查询物流单列表")
    @GetMapping("/shipment/page")
    public Result<PageResult<LogisticsShipment>> getShipmentPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String shipmentNo,
            @RequestParam(required = false) String contractNo,
            @RequestParam(required = false) String transportMode,
            @RequestParam(required = false) String status) {
        return Result.success(logisticsService.getShipmentPage(current, size, shipmentNo, 
                contractNo, transportMode, status));
    }
    
    @Operation(summary = "根据ID查询物流单详情")
    @GetMapping("/shipment/{id}")
    public Result<LogisticsShipment> getShipmentById(@PathVariable Long id) {
        return Result.success(logisticsService.getShipmentById(id));
    }
    
    @Operation(summary = "根据ID查询物流单节点列表")
    @GetMapping("/shipment/{id}/nodes")
    public Result<List<LogisticsNode>> getShipmentNodes(@PathVariable Long id) {
        return Result.success(logisticsService.getShipmentNodes(id));
    }
    
    @Operation(summary = "根据ID查询物流单预警列表")
    @GetMapping("/shipment/{id}/alerts")
    public Result<List<LogisticsAlert>> getShipmentAlerts(@PathVariable Long id) {
        return Result.success(logisticsService.getShipmentAlerts(id));
    }
    
    @Operation(summary = "创建物流单")
    @PostMapping("/shipment")
    public Result<Long> createShipment(@RequestBody LogisticsShipment shipment) {
        return Result.success("创建成功", logisticsService.createShipment(shipment));
    }
    
    @Operation(summary = "更新物流单")
    @PutMapping("/shipment")
    public Result<Boolean> updateShipment(@RequestBody LogisticsShipment shipment) {
        return Result.success(logisticsService.updateShipment(shipment));
    }
    
    @Operation(summary = "添加物流节点")
    @PostMapping("/node")
    public Result<Long> addNode(@RequestBody LogisticsNode node) {
        return Result.success("添加成功", logisticsService.addNode(node));
    }
    
    @Operation(summary = "更新物流节点状态")
    @PostMapping("/node/{nodeId}/status")
    public Result<Boolean> updateNodeStatus(
            @PathVariable Long nodeId,
            @RequestParam String status,
            @RequestParam(required = false) String actualTime,
            @RequestParam(required = false) String operator,
            @RequestParam(required = false) String remark) {
        LocalDateTime time = actualTime != null ? LocalDateTime.parse(actualTime) : null;
        return Result.success(logisticsService.updateNodeStatus(nodeId, status, time, operator, remark));
    }
    
    @Operation(summary = "分页查询预警列表")
    @GetMapping("/alert/page")
    public Result<PageResult<LogisticsAlert>> getAlertPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String alertLevel) {
        return Result.success(logisticsService.getAlertPage(current, size, status, alertLevel));
    }
    
    @Operation(summary = "处理预警")
    @PostMapping("/alert/{alertId}/handle")
    public Result<Boolean> handleAlert(
            @PathVariable Long alertId,
            @RequestParam String handlerName,
            @RequestParam String handleRemark) {
        Long handlerId = SecurityUtils.getCurrentUserId();
        return Result.success(logisticsService.handleAlert(alertId, handlerId, handlerName, handleRemark));
    }
}
