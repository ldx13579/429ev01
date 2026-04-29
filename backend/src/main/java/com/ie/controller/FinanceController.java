package com.ie.controller;

import com.ie.common.PageResult;
import com.ie.common.Result;
import com.ie.entity.*;
import com.ie.service.FinanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Tag(name = "财务管理", description = "收付款、外汇核销、开票申请、退税流程、盈亏计算、应收应付台账")
@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
public class FinanceController {
    
    private final FinanceService financeService;
    
    @Operation(summary = "分页查询收付款记录")
    @GetMapping("/payment/page")
    public Result<PageResult<FinancePayment>> getPaymentPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String paymentNo,
            @RequestParam(required = false) String contractNo,
            @RequestParam(required = false) String paymentType,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) String status) {
        return Result.success(financeService.getPaymentPage(current, size, paymentNo, contractNo, 
                paymentType, paymentMethod, status));
    }
    
    @Operation(summary = "根据ID查询收付款记录")
    @GetMapping("/payment/{id}")
    public Result<FinancePayment> getPaymentById(@PathVariable Long id) {
        return Result.success(financeService.getPaymentById(id));
    }
    
    @Operation(summary = "查询收付款核销明细")
    @GetMapping("/payment/{id}/verify-details")
    public Result<List<FinancePaymentVerifyDetail>> getPaymentVerifyDetails(@PathVariable Long id) {
        return Result.success(financeService.getPaymentVerifyDetails(id));
    }
    
    @Operation(summary = "创建收付款记录")
    @PostMapping("/payment")
    public Result<Long> createPayment(@RequestBody FinancePayment payment) {
        return Result.success("创建成功", financeService.createPayment(payment));
    }
    
    @Operation(summary = "更新收付款记录")
    @PutMapping("/payment")
    public Result<Boolean> updatePayment(@RequestBody FinancePayment payment) {
        return Result.success(financeService.updatePayment(payment));
    }
    
    @Operation(summary = "分次核销收付款")
    @PostMapping("/payment/{id}/partial-verify")
    public Result<Long> partialVerifyPayment(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        BigDecimal verifyAmount = params.get("verifyAmount") != null ? 
                new BigDecimal(params.get("verifyAmount").toString()) : null;
        BigDecimal verifyAmountCny = params.get("verifyAmountCny") != null ? 
                new BigDecimal(params.get("verifyAmountCny").toString()) : null;
        BigDecimal exchangeRate = params.get("exchangeRate") != null ? 
                new BigDecimal(params.get("exchangeRate").toString()) : null;
        String verifyRemark = (String) params.get("verifyRemark");
        
        return Result.success("核销成功", financeService.partialVerifyPayment(
                id, verifyAmount, verifyAmountCny, exchangeRate, verifyRemark));
    }
    
    @Operation(summary = "全额核销收付款")
    @PostMapping("/payment/{id}/verify")
    public Result<Boolean> verifyPayment(
            @PathVariable Long id,
            @RequestParam(required = false) String verifyRemark) {
        return Result.success(financeService.verifyPayment(id, verifyRemark));
    }
    
    @Operation(summary = "分页查询外汇核销记录")
    @GetMapping("/verify/page")
    public Result<PageResult<FinanceVerify>> getVerifyPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String verifyNo,
            @RequestParam(required = false) String contractNo,
            @RequestParam(required = false) String verifyType,
            @RequestParam(required = false) String status) {
        return Result.success(financeService.getVerifyPage(current, size, verifyNo, contractNo, verifyType, status));
    }
    
    @Operation(summary = "根据ID查询核销记录")
    @GetMapping("/verify/{id}")
    public Result<FinanceVerify> getVerifyById(@PathVariable Long id) {
        return Result.success(financeService.getVerifyById(id));
    }
    
    @Operation(summary = "创建外汇核销记录")
    @PostMapping("/verify")
    public Result<Long> createVerify(@RequestBody FinanceVerify verify) {
        return Result.success("创建成功", financeService.createVerify(verify));
    }
    
    @Operation(summary = "分页查询开票记录")
    @GetMapping("/invoice/page")
    public Result<PageResult<FinanceInvoice>> getInvoicePage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String invoiceNo,
            @RequestParam(required = false) String contractNo,
            @RequestParam(required = false) String invoiceType,
            @RequestParam(required = false) String status) {
        return Result.success(financeService.getInvoicePage(current, size, invoiceNo, contractNo, invoiceType, status));
    }
    
    @Operation(summary = "根据ID查询开票记录")
    @GetMapping("/invoice/{id}")
    public Result<FinanceInvoice> getInvoiceById(@PathVariable Long id) {
        return Result.success(financeService.getInvoiceById(id));
    }
    
    @Operation(summary = "创建开票申请")
    @PostMapping("/invoice")
    public Result<Long> createInvoice(@RequestBody FinanceInvoice invoice) {
        return Result.success("创建成功", financeService.createInvoice(invoice));
    }
    
    @Operation(summary = "提交开票申请")
    @PostMapping("/invoice/{id}/submit")
    public Result<Boolean> submitInvoice(@PathVariable Long id) {
        return Result.success(financeService.submitInvoice(id));
    }
    
    @Operation(summary = "审批开票申请")
    @PostMapping("/invoice/{id}/approve")
    public Result<Boolean> approveInvoice(
            @PathVariable Long id,
            @RequestParam Boolean approved) {
        return Result.success(financeService.approveInvoice(id, approved));
    }
    
    @Operation(summary = "分页查询退税记录")
    @GetMapping("/tax-refund/page")
    public Result<PageResult<FinanceTaxRefund>> getTaxRefundPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String refundNo,
            @RequestParam(required = false) String contractNo,
            @RequestParam(required = false) String declarationNo,
            @RequestParam(required = false) String status) {
        return Result.success(financeService.getTaxRefundPage(current, size, refundNo, contractNo, declarationNo, status));
    }
    
    @Operation(summary = "根据ID查询退税记录")
    @GetMapping("/tax-refund/{id}")
    public Result<FinanceTaxRefund> getTaxRefundById(@PathVariable Long id) {
        return Result.success(financeService.getTaxRefundById(id));
    }
    
    @Operation(summary = "创建退税申请")
    @PostMapping("/tax-refund")
    public Result<Long> createTaxRefund(@RequestBody FinanceTaxRefund taxRefund) {
        return Result.success("创建成功", financeService.createTaxRefund(taxRefund));
    }
    
    @Operation(summary = "提交退税申请")
    @PostMapping("/tax-refund/{id}/submit")
    public Result<Boolean> submitTaxRefund(@PathVariable Long id) {
        return Result.success(financeService.submitTaxRefund(id));
    }
    
    @Operation(summary = "更新退税状态")
    @PostMapping("/tax-refund/{id}/status")
    public Result<Boolean> updateTaxRefundStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String rejectReason) {
        return Result.success(financeService.updateTaxRefundStatus(id, status, rejectReason));
    }
    
    @Operation(summary = "分页查询盈亏记录")
    @GetMapping("/profit/page")
    public Result<PageResult<FinanceProfit>> getProfitPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String contractNo,
            @RequestParam(required = false) String contractType) {
        return Result.success(financeService.getProfitPage(current, size, contractNo, contractType));
    }
    
    @Operation(summary = "根据ID查询盈亏记录")
    @GetMapping("/profit/{id}")
    public Result<FinanceProfit> getProfitById(@PathVariable Long id) {
        return Result.success(financeService.getProfitById(id));
    }
    
    @Operation(summary = "计算合同盈亏（自动从采购合同和物流单汇总成本）")
    @PostMapping("/profit/calculate/{contractId}")
    public Result<FinanceProfit> calculateProfit(
            @PathVariable Long contractId,
            @RequestParam(required = false) BigDecimal exchangeRate) {
        return Result.success(financeService.calculateProfit(contractId, exchangeRate));
    }
    
    @Operation(summary = "分页查询应收应付台账")
    @GetMapping("/ledger/page")
    public Result<PageResult<FinanceLedger>> getLedgerPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String ledgerNo,
            @RequestParam(required = false) String contractNo,
            @RequestParam(required = false) String ledgerType,
            @RequestParam(required = false) String status) {
        return Result.success(financeService.getLedgerPage(current, size, ledgerNo, contractNo, ledgerType, status));
    }
    
    @Operation(summary = "根据ID查询台账记录")
    @GetMapping("/ledger/{id}")
    public Result<FinanceLedger> getLedgerById(@PathVariable Long id) {
        return Result.success(financeService.getLedgerById(id));
    }
}
