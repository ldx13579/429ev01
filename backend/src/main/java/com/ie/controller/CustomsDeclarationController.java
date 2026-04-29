package com.ie.controller;

import com.ie.common.PageResult;
import com.ie.common.Result;
import com.ie.entity.CustomsDeclaration;
import com.ie.entity.DeclarationAttachment;
import com.ie.entity.DeclarationGoods;
import com.ie.service.CustomsDeclarationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Tag(name = "报关管理", description = "报关单生成、HS编码校验、状态跟踪等接口")
@RestController
@RequestMapping("/api/declaration")
@RequiredArgsConstructor
public class CustomsDeclarationController {
    
    private final CustomsDeclarationService declarationService;
    
    @Operation(summary = "分页查询报关单列表")
    @GetMapping("/page")
    public Result<PageResult<CustomsDeclaration>> getDeclarationPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String declarationNo,
            @RequestParam(required = false) String contractNo,
            @RequestParam(required = false) String declarationType,
            @RequestParam(required = false) String status) {
        return Result.success(declarationService.getDeclarationPage(current, size, declarationNo, 
                contractNo, declarationType, status));
    }
    
    @Operation(summary = "根据ID查询报关单详情")
    @GetMapping("/{id}")
    public Result<CustomsDeclaration> getDeclarationById(@PathVariable Long id) {
        return Result.success(declarationService.getDeclarationById(id));
    }
    
    @Operation(summary = "根据ID查询报关单商品列表")
    @GetMapping("/{id}/goods")
    public Result<List<DeclarationGoods>> getDeclarationGoods(@PathVariable Long id) {
        return Result.success(declarationService.getDeclarationGoods(id));
    }
    
    @Operation(summary = "根据ID查询报关单附件列表")
    @GetMapping("/{id}/attachments")
    public Result<List<DeclarationAttachment>> getDeclarationAttachments(@PathVariable Long id) {
        return Result.success(declarationService.getDeclarationAttachments(id));
    }
    
    @Operation(summary = "根据合同生成报关单")
    @PostMapping("/from-contract/{contractId}")
    public Result<Long> createFromContract(@PathVariable Long contractId) {
        return Result.success("生成成功", declarationService.createDeclarationFromContract(contractId));
    }
    
    @Operation(summary = "更新报关单")
    @PutMapping
    public Result<Boolean> updateDeclaration(@RequestBody Map<String, Object> params) {
        CustomsDeclaration declaration = convertToDeclaration(params);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> goodsListMap = (List<Map<String, Object>>) params.get("goodsList");
        List<DeclarationGoods> goodsList = convertToDeclarationGoodsList(goodsListMap);
        return Result.success(declarationService.updateDeclaration(declaration, goodsList));
    }
    
    @Operation(summary = "提交报关单")
    @PostMapping("/{id}/submit")
    public Result<Boolean> submitDeclaration(@PathVariable Long id) {
        return Result.success(declarationService.submitDeclaration(id));
    }
    
    @Operation(summary = "更新报关单状态")
    @PostMapping("/{id}/status")
    public Result<Boolean> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam String declarationStatus,
            @RequestParam(required = false) String remark) {
        return Result.success(declarationService.updateDeclarationStatus(id, status, declarationStatus, remark));
    }
    
    @Operation(summary = "HS编码校验")
    @PostMapping("/goods/{goodsId}/verify-hs")
    public Result<Boolean> verifyHsCode(
            @PathVariable Long goodsId,
            @RequestParam String hsCode,
            @RequestParam Boolean valid,
            @RequestParam(required = false) String remark) {
        return Result.success(declarationService.verifyHsCode(goodsId, hsCode, valid, remark));
    }
    
    @Operation(summary = "添加附件")
    @PostMapping("/{id}/attachment")
    public Result<Long> addAttachment(@PathVariable Long id, @RequestBody DeclarationAttachment attachment) {
        attachment.setDeclarationId(id);
        return Result.success(declarationService.addAttachment(attachment));
    }
    
    @Operation(summary = "删除附件")
    @DeleteMapping("/attachment/{attachmentId}")
    public Result<Boolean> deleteAttachment(@PathVariable Long attachmentId) {
        return Result.success(declarationService.deleteAttachment(attachmentId));
    }
    
    private CustomsDeclaration convertToDeclaration(Map<String, Object> params) {
        CustomsDeclaration declaration = new CustomsDeclaration();
        if (params.get("id") != null) {
            declaration.setId(Long.valueOf(params.get("id").toString()));
        }
        declaration.setDeclarationType((String) params.get("declarationType"));
        declaration.setTradeType((String) params.get("tradeType"));
        declaration.setTradeMode((String) params.get("tradeMode"));
        declaration.setCustomsCode((String) params.get("customsCode"));
        declaration.setCustomsName((String) params.get("customsName"));
        declaration.setConsignee((String) params.get("consignee"));
        declaration.setConsignor((String) params.get("consignor"));
        declaration.setDeclarant((String) params.get("declarant"));
        declaration.setDeclarantPhone((String) params.get("declarantPhone"));
        declaration.setTransportMode((String) params.get("transportMode"));
        declaration.setTransportName((String) params.get("transportName"));
        declaration.setVoyageNo((String) params.get("voyageNo"));
        declaration.setBillNo((String) params.get("billNo"));
        declaration.setLoadingPort((String) params.get("loadingPort"));
        declaration.setUnloadingPort((String) params.get("unloadingPort"));
        declaration.setDestinationPort((String) params.get("destinationPort"));
        declaration.setCurrency((String) params.get("currency"));
        declaration.setRemark((String) params.get("remark"));
        
        if (params.get("totalAmount") != null) {
            declaration.setTotalAmount(new BigDecimal(params.get("totalAmount").toString()));
        }
        if (params.get("totalTax") != null) {
            declaration.setTotalTax(new BigDecimal(params.get("totalTax").toString()));
        }
        
        return declaration;
    }
    
    private List<DeclarationGoods> convertToDeclarationGoodsList(List<Map<String, Object>> goodsListMap) {
        if (goodsListMap == null) {
            return null;
        }
        return goodsListMap.stream().map(this::convertToDeclarationGoods).toList();
    }
    
    private DeclarationGoods convertToDeclarationGoods(Map<String, Object> params) {
        DeclarationGoods goods = new DeclarationGoods();
        if (params.get("id") != null) {
            goods.setId(Long.valueOf(params.get("id").toString()));
        }
        goods.setGoodsNo((Integer) params.get("goodsNo"));
        goods.setGoodsName((String) params.get("goodsName"));
        goods.setGoodsNameEn((String) params.get("goodsNameEn"));
        goods.setGoodsSpec((String) params.get("goodsSpec"));
        goods.setHsCode((String) params.get("hsCode"));
        goods.setUnit((String) params.get("unit"));
        goods.setCustomsUnit((String) params.get("customsUnit"));
        goods.setOriginCountry((String) params.get("originCountry"));
        goods.setDestinationCountry((String) params.get("destinationCountry"));
        goods.setTaxType((String) params.get("taxType"));
        goods.setCurrency((String) params.get("currency"));
        goods.setRemark((String) params.get("remark"));
        
        if (params.get("quantity") != null) {
            goods.setQuantity(new BigDecimal(params.get("quantity").toString()));
        }
        if (params.get("customsQuantity") != null) {
            goods.setCustomsQuantity(new BigDecimal(params.get("customsQuantity").toString()));
        }
        if (params.get("unitPrice") != null) {
            goods.setUnitPrice(new BigDecimal(params.get("unitPrice").toString()));
        }
        if (params.get("totalAmount") != null) {
            goods.setTotalAmount(new BigDecimal(params.get("totalAmount").toString()));
        }
        if (params.get("taxRate") != null) {
            goods.setTaxRate(new BigDecimal(params.get("taxRate").toString()));
        }
        if (params.get("taxAmount") != null) {
            goods.setTaxAmount(new BigDecimal(params.get("taxAmount").toString()));
        }
        
        return goods;
    }
}
