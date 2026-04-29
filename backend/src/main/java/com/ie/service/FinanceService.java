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
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinanceService {
    
    private final FinancePaymentMapper paymentMapper;
    private final FinanceVerifyMapper verifyMapper;
    private final FinanceInvoiceMapper invoiceMapper;
    private final FinanceTaxRefundMapper taxRefundMapper;
    private final FinanceProfitMapper profitMapper;
    private final FinanceLedgerMapper ledgerMapper;
    private final ContractMapper contractMapper;
    private final ContractGoodsMapper contractGoodsMapper;
    private final NoGenerator noGenerator;
    
    public PageResult<FinancePayment> getPaymentPage(Long current, Long size, String paymentNo,
                                                       String contractNo, String paymentType, String paymentMethod, String status) {
        Page<FinancePayment> page = new Page<>(current, size);
        
        LambdaQueryWrapper<FinancePayment> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(paymentNo), FinancePayment::getPaymentNo, paymentNo)
                .like(StringUtils.hasText(contractNo), FinancePayment::getContractNo, contractNo)
                .eq(StringUtils.hasText(paymentType), FinancePayment::getPaymentType, paymentType)
                .eq(StringUtils.hasText(paymentMethod), FinancePayment::getPaymentMethod, paymentMethod)
                .eq(StringUtils.hasText(status), FinancePayment::getStatus, status)
                .orderByDesc(FinancePayment::getCreateTime);
        
        Page<FinancePayment> result = paymentMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public FinancePayment getPaymentById(Long id) {
        FinancePayment payment = paymentMapper.selectById(id);
        if (payment == null) {
            throw new BusinessException("收付款记录不存在");
        }
        return payment;
    }
    
    @Transactional
    public Long createPayment(FinancePayment payment) {
        payment.setPaymentNo(noGenerator.generatePaymentNo());
        payment.setStatus("PENDING");
        
        if (payment.getAmount() != null && payment.getExchangeRate() != null) {
            payment.setAmountCny(payment.getAmount().multiply(payment.getExchangeRate())
                    .setScale(2, RoundingMode.HALF_UP));
        }
        
        paymentMapper.insert(payment);
        
        createLedgerFromPayment(payment);
        
        return payment.getId();
    }
    
    @Transactional
    public boolean updatePayment(FinancePayment payment) {
        FinancePayment existPayment = paymentMapper.selectById(payment.getId());
        if (existPayment == null) {
            throw new BusinessException("收付款记录不存在");
        }
        
        if ("VERIFIED".equals(existPayment.getStatus())) {
            throw new BusinessException("已核销的收付款记录不能修改");
        }
        
        if (payment.getAmount() != null && payment.getExchangeRate() != null) {
            payment.setAmountCny(payment.getAmount().multiply(payment.getExchangeRate())
                    .setScale(2, RoundingMode.HALF_UP));
        }
        
        paymentMapper.updateById(payment);
        return true;
    }
    
    @Transactional
    public boolean verifyPayment(Long id, String verifyRemark) {
        FinancePayment payment = paymentMapper.selectById(id);
        if (payment == null) {
            throw new BusinessException("收付款记录不存在");
        }
        
        if ("VERIFIED".equals(payment.getStatus())) {
            throw new BusinessException("该记录已核销");
        }
        
        payment.setStatus("VERIFIED");
        payment.setVerifyBy(SecurityUtils.getCurrentUserId());
        payment.setVerifyTime(LocalDateTime.now());
        payment.setVerifyRemark(verifyRemark);
        paymentMapper.updateById(payment);
        
        updateLedgerFromPayment(payment);
        
        return true;
    }
    
    public PageResult<FinanceVerify> getVerifyPage(Long current, Long size, String verifyNo,
                                                     String contractNo, String verifyType, String status) {
        Page<FinanceVerify> page = new Page<>(current, size);
        
        LambdaQueryWrapper<FinanceVerify> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(verifyNo), FinanceVerify::getVerifyNo, verifyNo)
                .like(StringUtils.hasText(contractNo), FinanceVerify::getContractNo, contractNo)
                .eq(StringUtils.hasText(verifyType), FinanceVerify::getVerifyType, verifyType)
                .eq(StringUtils.hasText(status), FinanceVerify::getStatus, status)
                .orderByDesc(FinanceVerify::getCreateTime);
        
        Page<FinanceVerify> result = verifyMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public FinanceVerify getVerifyById(Long id) {
        FinanceVerify verify = verifyMapper.selectById(id);
        if (verify == null) {
            throw new BusinessException("核销记录不存在");
        }
        return verify;
    }
    
    @Transactional
    public Long createVerify(FinanceVerify verify) {
        verify.setVerifyNo(noGenerator.generateVerifyNo());
        verify.setStatus("PENDING");
        
        if (verify.getAmount() != null && verify.getExchangeRate() != null) {
            verify.setAmountCny(verify.getAmount().multiply(verify.getExchangeRate())
                    .setScale(2, RoundingMode.HALF_UP));
        }
        
        verifyMapper.insert(verify);
        return verify.getId();
    }
    
    public PageResult<FinanceInvoice> getInvoicePage(Long current, Long size, String invoiceNo,
                                                       String contractNo, String invoiceType, String status) {
        Page<FinanceInvoice> page = new Page<>(current, size);
        
        LambdaQueryWrapper<FinanceInvoice> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(invoiceNo), FinanceInvoice::getInvoiceNo, invoiceNo)
                .like(StringUtils.hasText(contractNo), FinanceInvoice::getContractNo, contractNo)
                .eq(StringUtils.hasText(invoiceType), FinanceInvoice::getInvoiceType, invoiceType)
                .eq(StringUtils.hasText(status), FinanceInvoice::getStatus, status)
                .orderByDesc(FinanceInvoice::getCreateTime);
        
        Page<FinanceInvoice> result = invoiceMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public FinanceInvoice getInvoiceById(Long id) {
        FinanceInvoice invoice = invoiceMapper.selectById(id);
        if (invoice == null) {
            throw new BusinessException("开票记录不存在");
        }
        return invoice;
    }
    
    @Transactional
    public Long createInvoice(FinanceInvoice invoice) {
        invoice.setInvoiceNo(noGenerator.generateInvoiceNo());
        invoice.setStatus("DRAFT");
        
        if (invoice.getAmount() != null && invoice.getTaxRate() != null) {
            invoice.setTaxAmount(invoice.getAmount().multiply(invoice.getTaxRate())
                    .setScale(2, RoundingMode.HALF_UP));
            invoice.setTotalAmount(invoice.getAmount().add(invoice.getTaxAmount()));
        }
        
        invoiceMapper.insert(invoice);
        return invoice.getId();
    }
    
    @Transactional
    public boolean submitInvoice(Long id) {
        FinanceInvoice invoice = invoiceMapper.selectById(id);
        if (invoice == null) {
            throw new BusinessException("开票记录不存在");
        }
        
        if (!"DRAFT".equals(invoice.getStatus())) {
            throw new BusinessException("只有草稿状态可以提交");
        }
        
        invoice.setStatus("SUBMITTED");
        invoiceMapper.updateById(invoice);
        return true;
    }
    
    @Transactional
    public boolean approveInvoice(Long id, Boolean approved) {
        FinanceInvoice invoice = invoiceMapper.selectById(id);
        if (invoice == null) {
            throw new BusinessException("开票记录不存在");
        }
        
        if (!"SUBMITTED".equals(invoice.getStatus())) {
            throw new BusinessException("只有已提交状态可以审批");
        }
        
        invoice.setStatus(approved ? "APPROVED" : "REJECTED");
        invoiceMapper.updateById(invoice);
        return true;
    }
    
    public PageResult<FinanceTaxRefund> getTaxRefundPage(Long current, Long size, String refundNo,
                                                           String contractNo, String declarationNo, String status) {
        Page<FinanceTaxRefund> page = new Page<>(current, size);
        
        LambdaQueryWrapper<FinanceTaxRefund> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(refundNo), FinanceTaxRefund::getRefundNo, refundNo)
                .like(StringUtils.hasText(contractNo), FinanceTaxRefund::getContractNo, contractNo)
                .like(StringUtils.hasText(declarationNo), FinanceTaxRefund::getDeclarationNo, declarationNo)
                .eq(StringUtils.hasText(status), FinanceTaxRefund::getStatus, status)
                .orderByDesc(FinanceTaxRefund::getCreateTime);
        
        Page<FinanceTaxRefund> result = taxRefundMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public FinanceTaxRefund getTaxRefundById(Long id) {
        FinanceTaxRefund taxRefund = taxRefundMapper.selectById(id);
        if (taxRefund == null) {
            throw new BusinessException("退税记录不存在");
        }
        return taxRefund;
    }
    
    @Transactional
    public Long createTaxRefund(FinanceTaxRefund taxRefund) {
        taxRefund.setRefundNo(noGenerator.generateTaxRefundNo());
        taxRefund.setStatus("DRAFT");
        
        if (taxRefund.getTaxAmount() != null && taxRefund.getRefundRate() != null) {
            taxRefund.setRefundAmount(taxRefund.getTaxAmount().multiply(taxRefund.getRefundRate())
                    .setScale(2, RoundingMode.HALF_UP));
        }
        
        taxRefundMapper.insert(taxRefund);
        return taxRefund.getId();
    }
    
    @Transactional
    public boolean submitTaxRefund(Long id) {
        FinanceTaxRefund taxRefund = taxRefundMapper.selectById(id);
        if (taxRefund == null) {
            throw new BusinessException("退税记录不存在");
        }
        
        if (!"DRAFT".equals(taxRefund.getStatus())) {
            throw new BusinessException("只有草稿状态可以提交");
        }
        
        taxRefund.setStatus("SUBMITTED");
        taxRefundMapper.updateById(taxRefund);
        return true;
    }
    
    @Transactional
    public boolean updateTaxRefundStatus(Long id, String status, String rejectReason) {
        FinanceTaxRefund taxRefund = taxRefundMapper.selectById(id);
        if (taxRefund == null) {
            throw new BusinessException("退税记录不存在");
        }
        
        taxRefund.setStatus(status);
        if ("REJECTED".equals(status)) {
            taxRefund.setRejectReason(rejectReason);
        }
        taxRefundMapper.updateById(taxRefund);
        return true;
    }
    
    public PageResult<FinanceProfit> getProfitPage(Long current, Long size, String contractNo, String contractType) {
        Page<FinanceProfit> page = new Page<>(current, size);
        
        LambdaQueryWrapper<FinanceProfit> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(contractNo), FinanceProfit::getContractNo, contractNo)
                .eq(StringUtils.hasText(contractType), FinanceProfit::getContractType, contractType)
                .orderByDesc(FinanceProfit::getCreateTime);
        
        Page<FinanceProfit> result = profitMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public FinanceProfit getProfitById(Long id) {
        FinanceProfit profit = profitMapper.selectById(id);
        if (profit == null) {
            throw new BusinessException("盈亏记录不存在");
        }
        return profit;
    }
    
    @Transactional
    public FinanceProfit calculateProfit(Long contractId, BigDecimal exchangeRate) {
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        
        FinanceProfit existProfit = profitMapper.selectOne(
                new LambdaQueryWrapper<FinanceProfit>().eq(FinanceProfit::getContractId, contractId));
        
        FinanceProfit profit = existProfit != null ? existProfit : new FinanceProfit();
        profit.setContractId(contractId);
        profit.setContractNo(contract.getContractNo());
        profit.setContractType(contract.getContractType());
        profit.setCurrency(contract.getCurrency());
        
        List<ContractGoods> goodsList = contractGoodsMapper.selectList(
                new LambdaQueryWrapper<ContractGoods>().eq(ContractGoods::getContractId, contractId));
        
        BigDecimal totalAmount = goodsList.stream()
                .map(g -> g.getTotalAmount() != null ? g.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        profit.setSalesAmount(totalAmount);
        
        if (exchangeRate != null) {
            profit.setSalesAmountCny(totalAmount.multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP));
        }
        
        if (profit.getCostAmount() == null) {
            profit.setCostAmount(BigDecimal.ZERO);
        }
        if (profit.getCostAmountCny() == null) {
            profit.setCostAmountCny(BigDecimal.ZERO);
        }
        if (profit.getFreight() == null) {
            profit.setFreight(BigDecimal.ZERO);
        }
        if (profit.getInsurance() == null) {
            profit.setInsurance(BigDecimal.ZERO);
        }
        if (profit.getOtherExpenses() == null) {
            profit.setOtherExpenses(BigDecimal.ZERO);
        }
        if (profit.getTaxAmount() == null) {
            profit.setTaxAmount(BigDecimal.ZERO);
        }
        if (profit.getTaxRefund() == null) {
            profit.setTaxRefund(BigDecimal.ZERO);
        }
        if (profit.getExchangeGain() == null) {
            profit.setExchangeGain(BigDecimal.ZERO);
        }
        if (profit.getExchangeLoss() == null) {
            profit.setExchangeLoss(BigDecimal.ZERO);
        }
        
        BigDecimal totalExpenses = profit.getCostAmountCny()
                .add(profit.getFreight())
                .add(profit.getInsurance())
                .add(profit.getOtherExpenses())
                .add(profit.getTaxAmount())
                .subtract(profit.getTaxRefund())
                .add(profit.getExchangeLoss())
                .subtract(profit.getExchangeGain());
        
        BigDecimal profitAmount = (profit.getSalesAmountCny() != null ? profit.getSalesAmountCny() : BigDecimal.ZERO)
                .subtract(totalExpenses);
        profit.setProfitAmount(profitAmount.setScale(2, RoundingMode.HALF_UP));
        
        if (profit.getSalesAmountCny() != null && profit.getSalesAmountCny().compareTo(BigDecimal.ZERO) > 0) {
            profit.setProfitMargin(profitAmount.divide(profit.getSalesAmountCny(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100")));
        } else {
            profit.setProfitMargin(BigDecimal.ZERO);
        }
        
        profit.setStatus("CALCULATED");
        
        if (existProfit != null) {
            profitMapper.updateById(profit);
        } else {
            profitMapper.insert(profit);
        }
        
        return profit;
    }
    
    public PageResult<FinanceLedger> getLedgerPage(Long current, Long size, String ledgerNo,
                                                     String contractNo, String ledgerType, String status) {
        Page<FinanceLedger> page = new Page<>(current, size);
        
        LambdaQueryWrapper<FinanceLedger> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(ledgerNo), FinanceLedger::getLedgerNo, ledgerNo)
                .like(StringUtils.hasText(contractNo), FinanceLedger::getContractNo, contractNo)
                .eq(StringUtils.hasText(ledgerType), FinanceLedger::getLedgerType, ledgerType)
                .eq(StringUtils.hasText(status), FinanceLedger::getStatus, status)
                .orderByDesc(FinanceLedger::getCreateTime);
        
        Page<FinanceLedger> result = ledgerMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public FinanceLedger getLedgerById(Long id) {
        FinanceLedger ledger = ledgerMapper.selectById(id);
        if (ledger == null) {
            throw new BusinessException("台账记录不存在");
        }
        return ledger;
    }
    
    private void createLedgerFromPayment(FinancePayment payment) {
        FinanceLedger ledger = new FinanceLedger();
        ledger.setLedgerNo(noGenerator.generateLedgerNo());
        ledger.setContractId(payment.getContractId());
        ledger.setContractNo(payment.getContractNo());
        ledger.setLedgerType(payment.getPaymentType());
        ledger.setBusinessType("PAYMENT");
        ledger.setCurrency(payment.getCurrency());
        ledger.setAmount(payment.getAmount());
        ledger.setAmountCny(payment.getAmountCny());
        ledger.setExchangeRate(payment.getExchangeRate());
        ledger.setDueDate(payment.getPaymentDate());
        ledger.setPaidAmount(BigDecimal.ZERO);
        ledger.setUnpaidAmount(payment.getAmount());
        ledger.setStatus("PENDING");
        ledger.setRemark(payment.getRemark());
        ledgerMapper.insert(ledger);
    }
    
    private void updateLedgerFromPayment(FinancePayment payment) {
        List<FinanceLedger> ledgers = ledgerMapper.selectList(
                new LambdaQueryWrapper<FinanceLedger>()
                        .eq(FinanceLedger::getContractId, payment.getContractId())
                        .eq(FinanceLedger::getBusinessType, "PAYMENT"));
        
        for (FinanceLedger ledger : ledgers) {
            ledger.setActualDate(payment.getPaymentDate());
            ledger.setPaidAmount(payment.getAmount());
            ledger.setUnpaidAmount(BigDecimal.ZERO);
            ledger.setStatus("COMPLETED");
            ledgerMapper.updateById(ledger);
        }
    }
}
