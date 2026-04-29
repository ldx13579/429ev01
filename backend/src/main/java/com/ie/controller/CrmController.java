package com.ie.controller;

import com.ie.common.PageResult;
import com.ie.common.Result;
import com.ie.entity.*;
import com.ie.service.CrmService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "客户与供应商管理", description = "客户、供应商、货代、联系人、沟通记录、交易记录管理")
@RestController
@RequestMapping("/api/crm")
@RequiredArgsConstructor
public class CrmController {
    
    private final CrmService crmService;
    
    @Operation(summary = "分页查询客户列表")
    @GetMapping("/customer/page")
    public Result<PageResult<CrmCustomer>> getCustomerPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String customerCode,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String customerType,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String status) {
        return Result.success(crmService.getCustomerPage(current, size, customerCode, customerName, 
                customerType, country, status));
    }
    
    @Operation(summary = "根据ID查询客户详情")
    @GetMapping("/customer/{id}")
    public Result<CrmCustomer> getCustomerById(@PathVariable Long id) {
        return Result.success(crmService.getCustomerById(id));
    }
    
    @Operation(summary = "创建客户")
    @PostMapping("/customer")
    public Result<Long> createCustomer(@RequestBody CrmCustomer customer) {
        return Result.success("创建成功", crmService.createCustomer(customer));
    }
    
    @Operation(summary = "更新客户")
    @PutMapping("/customer")
    public Result<Boolean> updateCustomer(@RequestBody CrmCustomer customer) {
        return Result.success(crmService.updateCustomer(customer));
    }
    
    @Operation(summary = "删除客户（逻辑删除）")
    @DeleteMapping("/customer/{id}")
    public Result<Boolean> deleteCustomer(@PathVariable Long id) {
        return Result.success(crmService.deleteCustomer(id));
    }
    
    @Operation(summary = "分页查询供应商列表")
    @GetMapping("/supplier/page")
    public Result<PageResult<CrmSupplier>> getSupplierPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String supplierCode,
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) String supplierType,
            @RequestParam(required = false) String status) {
        return Result.success(crmService.getSupplierPage(current, size, supplierCode, supplierName, 
                supplierType, status));
    }
    
    @Operation(summary = "根据ID查询供应商详情")
    @GetMapping("/supplier/{id}")
    public Result<CrmSupplier> getSupplierById(@PathVariable Long id) {
        return Result.success(crmService.getSupplierById(id));
    }
    
    @Operation(summary = "创建供应商")
    @PostMapping("/supplier")
    public Result<Long> createSupplier(@RequestBody CrmSupplier supplier) {
        return Result.success("创建成功", crmService.createSupplier(supplier));
    }
    
    @Operation(summary = "更新供应商")
    @PutMapping("/supplier")
    public Result<Boolean> updateSupplier(@RequestBody CrmSupplier supplier) {
        return Result.success(crmService.updateSupplier(supplier));
    }
    
    @Operation(summary = "删除供应商（逻辑删除）")
    @DeleteMapping("/supplier/{id}")
    public Result<Boolean> deleteSupplier(@PathVariable Long id) {
        return Result.success(crmService.deleteSupplier(id));
    }
    
    @Operation(summary = "分页查询货代列表")
    @GetMapping("/forwarder/page")
    public Result<PageResult<CrmForwarder>> getForwarderPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String forwarderCode,
            @RequestParam(required = false) String forwarderName,
            @RequestParam(required = false) String forwarderType,
            @RequestParam(required = false) String status) {
        return Result.success(crmService.getForwarderPage(current, size, forwarderCode, forwarderName, 
                forwarderType, status));
    }
    
    @Operation(summary = "根据ID查询货代详情")
    @GetMapping("/forwarder/{id}")
    public Result<CrmForwarder> getForwarderById(@PathVariable Long id) {
        return Result.success(crmService.getForwarderById(id));
    }
    
    @Operation(summary = "创建货代")
    @PostMapping("/forwarder")
    public Result<Long> createForwarder(@RequestBody CrmForwarder forwarder) {
        return Result.success("创建成功", crmService.createForwarder(forwarder));
    }
    
    @Operation(summary = "更新货代")
    @PutMapping("/forwarder")
    public Result<Boolean> updateForwarder(@RequestBody CrmForwarder forwarder) {
        return Result.success(crmService.updateForwarder(forwarder));
    }
    
    @Operation(summary = "删除货代（逻辑删除）")
    @DeleteMapping("/forwarder/{id}")
    public Result<Boolean> deleteForwarder(@PathVariable Long id) {
        return Result.success(crmService.deleteForwarder(id));
    }
    
    @Operation(summary = "查询联系人列表")
    @GetMapping("/contact/list")
    public Result<List<CrmContact>> getContacts(
            @RequestParam String businessType,
            @RequestParam Long businessId) {
        return Result.success(crmService.getContacts(businessType, businessId));
    }
    
    @Operation(summary = "根据ID查询联系人详情")
    @GetMapping("/contact/{id}")
    public Result<CrmContact> getContactById(@PathVariable Long id) {
        return Result.success(crmService.getContactById(id));
    }
    
    @Operation(summary = "创建联系人")
    @PostMapping("/contact")
    public Result<Long> createContact(@RequestBody CrmContact contact) {
        return Result.success("创建成功", crmService.createContact(contact));
    }
    
    @Operation(summary = "更新联系人")
    @PutMapping("/contact")
    public Result<Boolean> updateContact(@RequestBody CrmContact contact) {
        return Result.success(crmService.updateContact(contact));
    }
    
    @Operation(summary = "删除联系人")
    @DeleteMapping("/contact/{id}")
    public Result<Boolean> deleteContact(@PathVariable Long id) {
        return Result.success(crmService.deleteContact(id));
    }
    
    @Operation(summary = "分页查询沟通记录")
    @GetMapping("/communication/page")
    public Result<PageResult<CrmCommunication>> getCommunicationPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam String businessType,
            @RequestParam(required = false) Long businessId,
            @RequestParam(required = false) String communicationType) {
        return Result.success(crmService.getCommunicationPage(current, size, businessType, businessId, communicationType));
    }
    
    @Operation(summary = "根据ID查询沟通记录详情")
    @GetMapping("/communication/{id}")
    public Result<CrmCommunication> getCommunicationById(@PathVariable Long id) {
        return Result.success(crmService.getCommunicationById(id));
    }
    
    @Operation(summary = "创建沟通记录")
    @PostMapping("/communication")
    public Result<Long> createCommunication(@RequestBody CrmCommunication communication) {
        return Result.success("创建成功", crmService.createCommunication(communication));
    }
    
    @Operation(summary = "更新沟通记录")
    @PutMapping("/communication")
    public Result<Boolean> updateCommunication(@RequestBody CrmCommunication communication) {
        return Result.success(crmService.updateCommunication(communication));
    }
    
    @Operation(summary = "删除沟通记录")
    @DeleteMapping("/communication/{id}")
    public Result<Boolean> deleteCommunication(@PathVariable Long id) {
        return Result.success(crmService.deleteCommunication(id));
    }
    
    @Operation(summary = "分页查询交易记录")
    @GetMapping("/transaction/page")
    public Result<PageResult<CrmTransactionRecord>> getTransactionRecordPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam String businessType,
            @RequestParam(required = false) Long businessId,
            @RequestParam(required = false) String transactionType) {
        return Result.success(crmService.getTransactionRecordPage(current, size, businessType, businessId, transactionType));
    }
    
    @Operation(summary = "根据ID查询交易记录详情")
    @GetMapping("/transaction/{id}")
    public Result<CrmTransactionRecord> getTransactionRecordById(@PathVariable Long id) {
        return Result.success(crmService.getTransactionRecordById(id));
    }
    
    @Operation(summary = "创建交易记录")
    @PostMapping("/transaction")
    public Result<Long> createTransactionRecord(@RequestBody CrmTransactionRecord record) {
        return Result.success("创建成功", crmService.createTransactionRecord(record));
    }
}
