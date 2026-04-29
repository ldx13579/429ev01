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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CrmService {
    
    private final CrmCustomerMapper customerMapper;
    private final CrmSupplierMapper supplierMapper;
    private final CrmForwarderMapper forwarderMapper;
    private final CrmContactMapper contactMapper;
    private final CrmCommunicationMapper communicationMapper;
    private final CrmTransactionRecordMapper transactionRecordMapper;
    private final NoGenerator noGenerator;
    
    public PageResult<CrmCustomer> getCustomerPage(Long current, Long size, String customerCode,
                                                     String customerName, String customerType, String country, String status) {
        Page<CrmCustomer> page = new Page<>(current, size);
        
        LambdaQueryWrapper<CrmCustomer> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(customerCode), CrmCustomer::getCustomerCode, customerCode)
                .like(StringUtils.hasText(customerName), CrmCustomer::getCustomerName, customerName)
                .eq(StringUtils.hasText(customerType), CrmCustomer::getCustomerType, customerType)
                .eq(StringUtils.hasText(country), CrmCustomer::getCountry, country)
                .eq(StringUtils.hasText(status), CrmCustomer::getStatus, status)
                .orderByDesc(CrmCustomer::getCreateTime);
        
        Page<CrmCustomer> result = customerMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public CrmCustomer getCustomerById(Long id) {
        CrmCustomer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        return customer;
    }
    
    @Transactional
    public Long createCustomer(CrmCustomer customer) {
        customer.setCustomerCode(noGenerator.generateCustomerCode());
        customer.setStatus("ACTIVE");
        customer.setOwnerId(SecurityUtils.getCurrentUserId());
        customer.setOwnerName(SecurityUtils.getCurrentUserName());
        customer.setTotalOrders(0);
        customer.setTotalAmount(java.math.BigDecimal.ZERO);
        customerMapper.insert(customer);
        return customer.getId();
    }
    
    @Transactional
    public boolean updateCustomer(CrmCustomer customer) {
        CrmCustomer existCustomer = customerMapper.selectById(customer.getId());
        if (existCustomer == null) {
            throw new BusinessException("客户不存在");
        }
        customerMapper.updateById(customer);
        return true;
    }
    
    @Transactional
    public boolean deleteCustomer(Long id) {
        CrmCustomer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        customer.setStatus("INACTIVE");
        customerMapper.updateById(customer);
        return true;
    }
    
    public PageResult<CrmSupplier> getSupplierPage(Long current, Long size, String supplierCode,
                                                     String supplierName, String supplierType, String status) {
        Page<CrmSupplier> page = new Page<>(current, size);
        
        LambdaQueryWrapper<CrmSupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(supplierCode), CrmSupplier::getSupplierCode, supplierCode)
                .like(StringUtils.hasText(supplierName), CrmSupplier::getSupplierName, supplierName)
                .eq(StringUtils.hasText(supplierType), CrmSupplier::getSupplierType, supplierType)
                .eq(StringUtils.hasText(status), CrmSupplier::getStatus, status)
                .orderByDesc(CrmSupplier::getCreateTime);
        
        Page<CrmSupplier> result = supplierMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public CrmSupplier getSupplierById(Long id) {
        CrmSupplier supplier = supplierMapper.selectById(id);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }
        return supplier;
    }
    
    @Transactional
    public Long createSupplier(CrmSupplier supplier) {
        supplier.setSupplierCode(noGenerator.generateSupplierCode());
        supplier.setStatus("ACTIVE");
        supplier.setOwnerId(SecurityUtils.getCurrentUserId());
        supplier.setOwnerName(SecurityUtils.getCurrentUserName());
        supplier.setTotalOrders(0);
        supplier.setTotalAmount(java.math.BigDecimal.ZERO);
        supplierMapper.insert(supplier);
        return supplier.getId();
    }
    
    @Transactional
    public boolean updateSupplier(CrmSupplier supplier) {
        CrmSupplier existSupplier = supplierMapper.selectById(supplier.getId());
        if (existSupplier == null) {
            throw new BusinessException("供应商不存在");
        }
        supplierMapper.updateById(supplier);
        return true;
    }
    
    @Transactional
    public boolean deleteSupplier(Long id) {
        CrmSupplier supplier = supplierMapper.selectById(id);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }
        supplier.setStatus("INACTIVE");
        supplierMapper.updateById(supplier);
        return true;
    }
    
    public PageResult<CrmForwarder> getForwarderPage(Long current, Long size, String forwarderCode,
                                                       String forwarderName, String forwarderType, String status) {
        Page<CrmForwarder> page = new Page<>(current, size);
        
        LambdaQueryWrapper<CrmForwarder> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(forwarderCode), CrmForwarder::getForwarderCode, forwarderCode)
                .like(StringUtils.hasText(forwarderName), CrmForwarder::getForwarderName, forwarderName)
                .eq(StringUtils.hasText(forwarderType), CrmForwarder::getForwarderType, forwarderType)
                .eq(StringUtils.hasText(status), CrmForwarder::getStatus, status)
                .orderByDesc(CrmForwarder::getCreateTime);
        
        Page<CrmForwarder> result = forwarderMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public CrmForwarder getForwarderById(Long id) {
        CrmForwarder forwarder = forwarderMapper.selectById(id);
        if (forwarder == null) {
            throw new BusinessException("货代不存在");
        }
        return forwarder;
    }
    
    @Transactional
    public Long createForwarder(CrmForwarder forwarder) {
        forwarder.setForwarderCode(noGenerator.generateForwarderCode());
        forwarder.setStatus("ACTIVE");
        forwarder.setOwnerId(SecurityUtils.getCurrentUserId());
        forwarder.setOwnerName(SecurityUtils.getCurrentUserName());
        forwarder.setTotalShipments(0);
        forwarderMapper.insert(forwarder);
        return forwarder.getId();
    }
    
    @Transactional
    public boolean updateForwarder(CrmForwarder forwarder) {
        CrmForwarder existForwarder = forwarderMapper.selectById(forwarder.getId());
        if (existForwarder == null) {
            throw new BusinessException("货代不存在");
        }
        forwarderMapper.updateById(forwarder);
        return true;
    }
    
    @Transactional
    public boolean deleteForwarder(Long id) {
        CrmForwarder forwarder = forwarderMapper.selectById(id);
        if (forwarder == null) {
            throw new BusinessException("货代不存在");
        }
        forwarder.setStatus("INACTIVE");
        forwarderMapper.updateById(forwarder);
        return true;
    }
    
    public List<CrmContact> getContacts(String businessType, Long businessId) {
        return contactMapper.selectList(new LambdaQueryWrapper<CrmContact>()
                .eq(CrmContact::getBusinessType, businessType)
                .eq(CrmContact::getBusinessId, businessId)
                .orderByAsc(CrmContact::getSort));
    }
    
    public CrmContact getContactById(Long id) {
        CrmContact contact = contactMapper.selectById(id);
        if (contact == null) {
            throw new BusinessException("联系人不存在");
        }
        return contact;
    }
    
    @Transactional
    public Long createContact(CrmContact contact) {
        Integer maxSort = contactMapper.selectOne(new LambdaQueryWrapper<CrmContact>()
                .eq(CrmContact::getBusinessType, contact.getBusinessType())
                .eq(CrmContact::getBusinessId, contact.getBusinessId())
                .orderByDesc(CrmContact::getSort)
                .last("LIMIT 1")) != null ?
                contactMapper.selectOne(new LambdaQueryWrapper<CrmContact>()
                        .eq(CrmContact::getBusinessType, contact.getBusinessType())
                        .eq(CrmContact::getBusinessId, contact.getBusinessId())
                        .orderByDesc(CrmContact::getSort)
                        .last("LIMIT 1")).getSort() : 0;
        
        contact.setSort(maxSort + 1);
        contact.setStatus("ACTIVE");
        contactMapper.insert(contact);
        return contact.getId();
    }
    
    @Transactional
    public boolean updateContact(CrmContact contact) {
        CrmContact existContact = contactMapper.selectById(contact.getId());
        if (existContact == null) {
            throw new BusinessException("联系人不存在");
        }
        contactMapper.updateById(contact);
        return true;
    }
    
    @Transactional
    public boolean deleteContact(Long id) {
        CrmContact contact = contactMapper.selectById(id);
        if (contact == null) {
            throw new BusinessException("联系人不存在");
        }
        contactMapper.deleteById(id);
        return true;
    }
    
    public PageResult<CrmCommunication> getCommunicationPage(Long current, Long size,
                                                              String businessType, Long businessId, String communicationType) {
        Page<CrmCommunication> page = new Page<>(current, size);
        
        LambdaQueryWrapper<CrmCommunication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CrmCommunication::getBusinessType, businessType)
                .eq(businessId != null, CrmCommunication::getBusinessId, businessId)
                .eq(StringUtils.hasText(communicationType), CrmCommunication::getCommunicationType, communicationType)
                .orderByDesc(CrmCommunication::getCommunicationTime);
        
        Page<CrmCommunication> result = communicationMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public CrmCommunication getCommunicationById(Long id) {
        CrmCommunication communication = communicationMapper.selectById(id);
        if (communication == null) {
            throw new BusinessException("沟通记录不存在");
        }
        return communication;
    }
    
    @Transactional
    public Long createCommunication(CrmCommunication communication) {
        communication.setCommunicatorId(SecurityUtils.getCurrentUserId());
        communication.setCommunicator(SecurityUtils.getCurrentUserName());
        if (communication.getCommunicationTime() == null) {
            communication.setCommunicationTime(LocalDateTime.now());
        }
        communication.setStatus("ACTIVE");
        communicationMapper.insert(communication);
        return communication.getId();
    }
    
    @Transactional
    public boolean updateCommunication(CrmCommunication communication) {
        CrmCommunication existCommunication = communicationMapper.selectById(communication.getId());
        if (existCommunication == null) {
            throw new BusinessException("沟通记录不存在");
        }
        communicationMapper.updateById(communication);
        return true;
    }
    
    @Transactional
    public boolean deleteCommunication(Long id) {
        CrmCommunication communication = communicationMapper.selectById(id);
        if (communication == null) {
            throw new BusinessException("沟通记录不存在");
        }
        communicationMapper.deleteById(id);
        return true;
    }
    
    public PageResult<CrmTransactionRecord> getTransactionRecordPage(Long current, Long size,
                                                                        String businessType, Long businessId, String transactionType) {
        Page<CrmTransactionRecord> page = new Page<>(current, size);
        
        LambdaQueryWrapper<CrmTransactionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CrmTransactionRecord::getBusinessType, businessType)
                .eq(businessId != null, CrmTransactionRecord::getBusinessId, businessId)
                .eq(StringUtils.hasText(transactionType), CrmTransactionRecord::getTransactionType, transactionType)
                .orderByDesc(CrmTransactionRecord::getTransactionDate);
        
        Page<CrmTransactionRecord> result = transactionRecordMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public CrmTransactionRecord getTransactionRecordById(Long id) {
        CrmTransactionRecord record = transactionRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("交易记录不存在");
        }
        return record;
    }
    
    @Transactional
    public Long createTransactionRecord(CrmTransactionRecord record) {
        record.setTransactionNo(noGenerator.generateTransactionNo());
        if (record.getTransactionDate() == null) {
            record.setTransactionDate(LocalDate.now());
        }
        record.setStatus("ACTIVE");
        
        if (record.getAmount() != null && record.getExchangeRate() != null) {
            record.setAmountCny(record.getAmount().multiply(record.getExchangeRate())
                    .setScale(2, java.math.RoundingMode.HALF_UP));
        }
        
        transactionRecordMapper.insert(record);
        
        updateBusinessStatistics(record);
        
        return record.getId();
    }
    
    private void updateBusinessStatistics(CrmTransactionRecord record) {
        if ("CUSTOMER".equals(record.getBusinessType())) {
            CrmCustomer customer = customerMapper.selectById(record.getBusinessId());
            if (customer != null) {
                customer.setTotalOrders(customer.getTotalOrders() + 1);
                customer.setTotalAmount(customer.getTotalAmount().add(
                        record.getAmountCny() != null ? record.getAmountCny() : record.getAmount()));
                customer.setLastDealDate(LocalDate.now());
                if (customer.getFirstDealDate() == null) {
                    customer.setFirstDealDate(LocalDate.now());
                }
                customerMapper.updateById(customer);
            }
        } else if ("SUPPLIER".equals(record.getBusinessType())) {
            CrmSupplier supplier = supplierMapper.selectById(record.getBusinessId());
            if (supplier != null) {
                supplier.setTotalOrders(supplier.getTotalOrders() + 1);
                supplier.setTotalAmount(supplier.getTotalAmount().add(
                        record.getAmountCny() != null ? record.getAmountCny() : record.getAmount()));
                supplier.setLastCooperationDate(LocalDate.now());
                if (supplier.getFirstCooperationDate() == null) {
                    supplier.setFirstCooperationDate(LocalDate.now());
                }
                supplierMapper.updateById(supplier);
            }
        } else if ("FORWARDER".equals(record.getBusinessType())) {
            CrmForwarder forwarder = forwarderMapper.selectById(record.getBusinessId());
            if (forwarder != null) {
                forwarder.setTotalShipments(forwarder.getTotalShipments() + 1);
                forwarder.setLastCooperationDate(LocalDate.now());
                if (forwarder.getFirstCooperationDate() == null) {
                    forwarder.setFirstCooperationDate(LocalDate.now());
                }
                forwarderMapper.updateById(forwarder);
            }
        }
    }
}
