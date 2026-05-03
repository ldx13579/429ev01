package com.ie.controller;

import com.ie.common.PageResult;
import com.ie.common.Result;
import com.ie.entity.*;
import com.ie.service.ContractService;
import com.ie.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Tag(name = "合同管理", description = "合同起草、审批、变更、归档等接口")
@RestController
@RequestMapping("/api/contract")
@RequiredArgsConstructor
public class ContractController {
    
    private final ContractService contractService;
    
    @Operation(summary = "分页查询合同列表")
    @GetMapping("/page")
    public Result<PageResult<Contract>> getContractPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String contractNo,
            @RequestParam(required = false) String contractName,
            @RequestParam(required = false) String contractType,
            @RequestParam(required = false) String tradeType,
            @RequestParam(required = false) String status) {
        return Result.success(contractService.getContractPage(current, size, contractNo, contractName, 
                contractType, tradeType, status));
    }
    
    @Operation(summary = "根据ID查询合同详情")
    @GetMapping("/{id}")
    public Result<Contract> getContractById(@PathVariable Long id) {
        return Result.success(contractService.getContractById(id));
    }
    
    @Operation(summary = "根据ID查询合同商品列表")
    @GetMapping("/{id}/goods")
    public Result<List<ContractGoods>> getContractGoods(@PathVariable Long id) {
        return Result.success(contractService.getContractGoods(id));
    }
    
    @Operation(summary = "创建合同")
    @PostMapping
    public Result<Long> createContract(@RequestBody Map<String, Object> params) {
        Contract contract = convertToContract(params);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> goodsListMap = (List<Map<String, Object>>) params.get("goodsList");
        List<ContractGoods> goodsList = convertToContractGoodsList(goodsListMap);
        return Result.success("创建成功", contractService.createContract(contract, goodsList));
    }
    
    @Operation(summary = "更新合同")
    @PutMapping
    public Result<Boolean> updateContract(@RequestBody Map<String, Object> params) {
        Contract contract = convertToContract(params);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> goodsListMap = (List<Map<String, Object>>) params.get("goodsList");
        List<ContractGoods> goodsList = convertToContractGoodsList(goodsListMap);
        return Result.success(contractService.updateContract(contract, goodsList));
    }
    
    @Operation(summary = "提交合同审批")
    @PostMapping("/{id}/submit")
    public Result<Boolean> submitContract(@PathVariable Long id) {
        return Result.success(contractService.submitContract(id));
    }
    
    @Operation(summary = "审批合同")
    @PostMapping("/{id}/approve")
    public Result<Boolean> approveContract(
            @PathVariable Long id,
            @RequestParam Boolean approved,
            @RequestParam(required = false) String remark) {
        Long userId = SecurityUtils.getCurrentUserId();
        String userName = SecurityUtils.getCurrentUserName();
        return Result.success(contractService.approveContract(id, approved, remark, userId, userName));
    }
    
    @Operation(summary = "归档合同")
    @PostMapping("/{id}/archive")
    public Result<Boolean> archiveContract(@PathVariable Long id) {
        return Result.success(contractService.archiveContract(id));
    }
    
    @Operation(summary = "合同变更申请")
    @PostMapping("/{id}/change")
    public Result<Long> changeContract(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        ContractChange change = new ContractChange();
        change.setChangeType((String) params.get("changeType"));
        change.setChangeReason((String) params.get("changeReason"));
        change.setChangeContent((String) params.get("changeContent"));
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> goodsListMap = (List<Map<String, Object>>) params.get("newGoodsList");
        List<ContractChangeGoods> newGoodsList = convertToContractChangeGoodsList(goodsListMap);
        
        @SuppressWarnings("unchecked")
        Map<String, Object> updatedContractMap = (Map<String, Object>) params.get("updatedContract");
        Contract updatedContract = updatedContractMap != null ? convertToContract(updatedContractMap) : null;
        
        return Result.success(contractService.changeContract(id, change, newGoodsList, updatedContract));
    }
    
    @Operation(summary = "查询合同变更记录")
    @GetMapping("/{id}/changes")
    public Result<List<ContractChange>> getContractChanges(@PathVariable Long id) {
        return Result.success(contractService.getContractChanges(id));
    }
    
    @Operation(summary = "查询变更商品明细")
    @GetMapping("/change/{changeId}/goods")
    public Result<List<ContractChangeGoods>> getChangeGoods(@PathVariable Long changeId) {
        return Result.success(contractService.getChangeGoods(changeId));
    }
    
    @Operation(summary = "审批合同变更")
    @PostMapping("/change/{changeId}/approve")
    public Result<Boolean> approveContractChange(
            @PathVariable Long changeId,
            @RequestParam Boolean approved,
            @RequestParam(required = false) String remark) {
        Long userId = SecurityUtils.getCurrentUserId();
        String userName = SecurityUtils.getCurrentUserName();
        return Result.success(contractService.approveContractChange(changeId, approved, remark, userId, userName));
    }
    
    private Contract convertToContract(Map<String, Object> params) {
        Contract contract = new Contract();
        if (params.get("id") != null) {
            contract.setId(Long.valueOf(params.get("id").toString()));
        }
        contract.setContractName((String) params.get("contractName"));
        contract.setContractType((String) params.get("contractType"));
        contract.setTradeType((String) params.get("tradeType"));
        contract.setTradeMode((String) params.get("tradeMode"));
        contract.setPartyA((String) params.get("partyA"));
        contract.setPartyAContact((String) params.get("partyAContact"));
        contract.setPartyAPhone((String) params.get("partyAPhone"));
        contract.setPartyB((String) params.get("partyB"));
        contract.setPartyBContact((String) params.get("partyBContact"));
        contract.setPartyBPhone((String) params.get("partyBPhone"));
        contract.setCurrency((String) params.get("currency"));
        contract.setDeliveryTerm((String) params.get("deliveryTerm"));
        contract.setDeliveryPlace((String) params.get("deliveryPlace"));
        contract.setPaymentMethod((String) params.get("paymentMethod"));
        contract.setRemark((String) params.get("remark"));
        
        if (params.get("totalAmount") != null) {
            contract.setTotalAmount(new java.math.BigDecimal(params.get("totalAmount").toString()));
        }
        
        return contract;
    }
    
    private List<ContractGoods> convertToContractGoodsList(List<Map<String, Object>> goodsListMap) {
        if (goodsListMap == null) {
            return null;
        }
        return goodsListMap.stream().map(this::convertToContractGoods).toList();
    }
    
    private ContractGoods convertToContractGoods(Map<String, Object> params) {
        ContractGoods goods = new ContractGoods();
        if (params.get("id") != null) {
            goods.setId(Long.valueOf(params.get("id").toString()));
        }
        goods.setGoodsName((String) params.get("goodsName"));
        goods.setGoodsNameEn((String) params.get("goodsNameEn"));
        goods.setGoodsSpec((String) params.get("goodsSpec"));
        goods.setHsCode((String) params.get("hsCode"));
        goods.setUnit((String) params.get("unit"));
        goods.setOriginCountry((String) params.get("originCountry"));
        goods.setDestinationCountry((String) params.get("destinationCountry"));
        goods.setCurrency((String) params.get("currency"));
        
        if (params.get("quantity") != null) {
            goods.setQuantity(new BigDecimal(params.get("quantity").toString()));
        }
        if (params.get("unitPrice") != null) {
            goods.setUnitPrice(new BigDecimal(params.get("unitPrice").toString()));
        }
        if (params.get("totalAmount") != null) {
            goods.setTotalAmount(new BigDecimal(params.get("totalAmount").toString()));
        }
        
        return goods;
    }
    
    private List<ContractChangeGoods> convertToContractChangeGoodsList(List<Map<String, Object>> goodsListMap) {
        if (goodsListMap == null) {
            return null;
        }
        return goodsListMap.stream().map(this::convertToContractChangeGoods).toList();
    }
    
    private ContractChangeGoods convertToContractChangeGoods(Map<String, Object> params) {
        ContractChangeGoods goods = new ContractChangeGoods();
        if (params.get("id") != null) {
            goods.setId(Long.valueOf(params.get("id").toString()));
        }
        goods.setGoodsName((String) params.get("goodsName"));
        goods.setGoodsNameEn((String) params.get("goodsNameEn"));
        goods.setGoodsSpec((String) params.get("goodsSpec"));
        goods.setHsCode((String) params.get("hsCode"));
        goods.setUnit((String) params.get("unit"));
        goods.setOriginCountry((String) params.get("originCountry"));
        goods.setDestinationCountry((String) params.get("destinationCountry"));
        goods.setCurrency((String) params.get("currency"));
        
        if (params.get("quantity") != null) {
            goods.setQuantity(new BigDecimal(params.get("quantity").toString()));
        }
        if (params.get("unitPrice") != null) {
            goods.setUnitPrice(new BigDecimal(params.get("unitPrice").toString()));
        }
        if (params.get("totalAmount") != null) {
            goods.setTotalAmount(new BigDecimal(params.get("totalAmount").toString()));
        }
        
        return goods;
    }
}
