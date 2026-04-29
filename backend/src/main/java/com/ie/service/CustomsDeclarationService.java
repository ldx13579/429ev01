package com.ie.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ie.common.BusinessException;
import com.ie.common.PageResult;
import com.ie.entity.*;
import com.ie.mapper.*;
import com.ie.utils.NoGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomsDeclarationService {
    
    private final CustomsDeclarationMapper declarationMapper;
    private final DeclarationGoodsMapper declarationGoodsMapper;
    private final DeclarationAttachmentMapper attachmentMapper;
    private final ContractMapper contractMapper;
    private final ContractGoodsMapper contractGoodsMapper;
    private final NoGenerator noGenerator;
    
    public PageResult<CustomsDeclaration> getDeclarationPage(Long current, Long size, String declarationNo,
                                                               String contractNo, String declarationType, String status) {
        Page<CustomsDeclaration> page = new Page<>(current, size);
        
        LambdaQueryWrapper<CustomsDeclaration> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(declarationNo), CustomsDeclaration::getDeclarationNo, declarationNo)
                .like(StringUtils.hasText(contractNo), CustomsDeclaration::getContractNo, contractNo)
                .eq(StringUtils.hasText(declarationType), CustomsDeclaration::getDeclarationType, declarationType)
                .eq(StringUtils.hasText(status), CustomsDeclaration::getStatus, status)
                .orderByDesc(CustomsDeclaration::getCreateTime);
        
        Page<CustomsDeclaration> result = declarationMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public CustomsDeclaration getDeclarationById(Long id) {
        CustomsDeclaration declaration = declarationMapper.selectById(id);
        if (declaration == null) {
            throw new BusinessException("报关单不存在");
        }
        return declaration;
    }
    
    public List<DeclarationGoods> getDeclarationGoods(Long declarationId) {
        return declarationGoodsMapper.selectList(new LambdaQueryWrapper<DeclarationGoods>()
                .eq(DeclarationGoods::getDeclarationId, declarationId)
                .orderByAsc(DeclarationGoods::getGoodsNo));
    }
    
    public List<DeclarationAttachment> getDeclarationAttachments(Long declarationId) {
        return attachmentMapper.selectList(new LambdaQueryWrapper<DeclarationAttachment>()
                .eq(DeclarationAttachment::getDeclarationId, declarationId)
                .orderByDesc(DeclarationAttachment::getCreateTime));
    }
    
    @Transactional
    public Long createDeclarationFromContract(Long contractId) {
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        
        if (!"APPROVED".equals(contract.getStatus())) {
            throw new BusinessException("只有已审批的合同才能生成报关单");
        }
        
        CustomsDeclaration declaration = new CustomsDeclaration();
        declaration.setContractId(contractId);
        declaration.setContractNo(contract.getContractNo());
        declaration.setDeclarationNo(noGenerator.generateDeclarationNo());
        declaration.setTradeType(contract.getTradeType());
        declaration.setTradeMode(contract.getTradeMode());
        declaration.setCurrency(contract.getCurrency());
        declaration.setTotalAmount(contract.getTotalAmount());
        declaration.setStatus("DRAFT");
        declaration.setDeclarationStatus("PENDING_SUBMIT");
        declarationMapper.insert(declaration);
        
        List<ContractGoods> contractGoodsList = contractGoodsMapper.selectList(
                new LambdaQueryWrapper<ContractGoods>().eq(ContractGoods::getContractId, contractId));
        
        for (ContractGoods contractGoods : contractGoodsList) {
            DeclarationGoods declarationGoods = new DeclarationGoods();
            declarationGoods.setDeclarationId(declaration.getId());
            declarationGoods.setDeclarationNo(declaration.getDeclarationNo());
            declarationGoods.setContractGoodsId(contractGoods.getId());
            declarationGoods.setGoodsNo(contractGoods.getGoodsNo());
            declarationGoods.setGoodsName(contractGoods.getGoodsName());
            declarationGoods.setGoodsNameEn(contractGoods.getGoodsNameEn());
            declarationGoods.setGoodsSpec(contractGoods.getGoodsSpec());
            declarationGoods.setHsCode(contractGoods.getHsCode());
            declarationGoods.setHsCodeStatus("PENDING_VERIFY");
            declarationGoods.setUnit(contractGoods.getUnit());
            declarationGoods.setQuantity(contractGoods.getQuantity());
            declarationGoods.setUnitPrice(contractGoods.getUnitPrice());
            declarationGoods.setTotalAmount(contractGoods.getTotalAmount());
            declarationGoods.setCurrency(contractGoods.getCurrency());
            declarationGoods.setOriginCountry(contractGoods.getOriginCountry());
            declarationGoods.setDestinationCountry(contractGoods.getDestinationCountry());
            declarationGoodsMapper.insert(declarationGoods);
        }
        
        return declaration.getId();
    }
    
    @Transactional
    public boolean updateDeclaration(CustomsDeclaration declaration, List<DeclarationGoods> goodsList) {
        CustomsDeclaration existDeclaration = declarationMapper.selectById(declaration.getId());
        if (existDeclaration == null) {
            throw new BusinessException("报关单不存在");
        }
        
        if (!"DRAFT".equals(existDeclaration.getStatus())) {
            throw new BusinessException("只有草稿状态的报关单可以修改");
        }
        
        declarationMapper.updateById(declaration);
        
        if (goodsList != null) {
            declarationGoodsMapper.delete(new LambdaQueryWrapper<DeclarationGoods>()
                    .eq(DeclarationGoods::getDeclarationId, declaration.getId()));
            
            for (DeclarationGoods goods : goodsList) {
                goods.setId(null);
                goods.setDeclarationId(declaration.getId());
                goods.setDeclarationNo(existDeclaration.getDeclarationNo());
                declarationGoodsMapper.insert(goods);
            }
        }
        
        return true;
    }
    
    @Transactional
    public boolean submitDeclaration(Long id) {
        CustomsDeclaration declaration = declarationMapper.selectById(id);
        if (declaration == null) {
            throw new BusinessException("报关单不存在");
        }
        
        if (!"DRAFT".equals(declaration.getStatus())) {
            throw new BusinessException("只有草稿状态的报关单可以提交");
        }
        
        declaration.setStatus("SUBMITTED");
        declaration.setDeclarationStatus("IN_PROGRESS");
        declaration.setSubmitTime(LocalDateTime.now());
        declarationMapper.updateById(declaration);
        
        return true;
    }
    
    @Transactional
    public boolean updateDeclarationStatus(Long id, String status, String declarationStatus, String remark) {
        CustomsDeclaration declaration = declarationMapper.selectById(id);
        if (declaration == null) {
            throw new BusinessException("报关单不存在");
        }
        
        if ("RELEASED".equals(status)) {
            declaration.setReleaseTime(LocalDateTime.now());
            declaration.setReleaseNo(noGenerator.generateReleaseNo());
        }
        
        if ("INSPECTING".equals(declarationStatus)) {
            declaration.setInspectionStatus("IN_PROGRESS");
            declaration.setInspectionTime(LocalDateTime.now());
        }
        
        declaration.setStatus(status);
        declaration.setDeclarationStatus(declarationStatus);
        declaration.setRemark(remark);
        declarationMapper.updateById(declaration);
        
        return true;
    }
    
    @Transactional
    public Long addAttachment(DeclarationAttachment attachment) {
        attachmentMapper.insert(attachment);
        return attachment.getId();
    }
    
    @Transactional
    public boolean deleteAttachment(Long id) {
        return attachmentMapper.deleteById(id) > 0;
    }
    
    @Transactional
    public boolean verifyHsCode(Long goodsId, String hsCode, Boolean valid, String remark) {
        DeclarationGoods goods = declarationGoodsMapper.selectById(goodsId);
        if (goods == null) {
            throw new BusinessException("商品信息不存在");
        }
        
        if (valid) {
            goods.setHsCodeStatus("VERIFIED");
        } else {
            goods.setHsCodeStatus("INVALID");
        }
        goods.setHsCode(hsCode);
        goods.setHsCodeRemark(remark);
        declarationGoodsMapper.updateById(goods);
        
        return true;
    }
}
