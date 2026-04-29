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
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContractService {
    
    private final ContractMapper contractMapper;
    private final ContractGoodsMapper contractGoodsMapper;
    private final ContractChangeMapper contractChangeMapper;
    private final ContractChangeGoodsMapper contractChangeGoodsMapper;
    private final ContractApprovalMapper contractApprovalMapper;
    private final NoGenerator noGenerator;
    
    public PageResult<Contract> getContractPage(Long current, Long size, String contractNo, String contractName,
                                                  String contractType, String tradeType, String status) {
        Page<Contract> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(contractNo), Contract::getContractNo, contractNo)
                .like(StringUtils.hasText(contractName), Contract::getContractName, contractName)
                .eq(StringUtils.hasText(contractType), Contract::getContractType, contractType)
                .eq(StringUtils.hasText(tradeType), Contract::getTradeType, tradeType)
                .eq(StringUtils.hasText(status), Contract::getStatus, status)
                .orderByDesc(Contract::getCreateTime);
        
        Page<Contract> result = contractMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
    
    public Contract getContractById(Long id) {
        Contract contract = contractMapper.selectById(id);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        return contract;
    }
    
    public List<ContractGoods> getContractGoods(Long contractId) {
        return contractGoodsMapper.selectList(new LambdaQueryWrapper<ContractGoods>()
                .eq(ContractGoods::getContractId, contractId)
                .orderByAsc(ContractGoods::getGoodsNo));
    }
    
    @Transactional
    public Long createContract(Contract contract, List<ContractGoods> goodsList) {
        contract.setContractNo(noGenerator.generateContractNo());
        contract.setStatus("DRAFT");
        contract.setVersion(1);
        contractMapper.insert(contract);
        
        if (goodsList != null && !goodsList.isEmpty()) {
            int goodsNo = 1;
            for (ContractGoods goods : goodsList) {
                goods.setContractId(contract.getId());
                goods.setContractNo(contract.getContractNo());
                goods.setGoodsNo(goodsNo++);
                contractGoodsMapper.insert(goods);
            }
        }
        
        return contract.getId();
    }
    
    @Transactional
    public boolean updateContract(Contract contract, List<ContractGoods> goodsList) {
        Contract existContract = contractMapper.selectById(contract.getId());
        if (existContract == null) {
            throw new BusinessException("合同不存在");
        }
        
        if (!"DRAFT".equals(existContract.getStatus())) {
            throw new BusinessException("只有草稿状态的合同可以修改");
        }
        
        contractMapper.updateById(contract);
        
        if (goodsList != null) {
            contractGoodsMapper.delete(new LambdaQueryWrapper<ContractGoods>()
                    .eq(ContractGoods::getContractId, contract.getId()));
            
            int goodsNo = 1;
            for (ContractGoods goods : goodsList) {
                goods.setId(null);
                goods.setContractId(contract.getId());
                goods.setContractNo(existContract.getContractNo());
                goods.setGoodsNo(goodsNo++);
                contractGoodsMapper.insert(goods);
            }
        }
        
        return true;
    }
    
    @Transactional
    public boolean submitContract(Long id) {
        Contract contract = contractMapper.selectById(id);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        
        if (!"DRAFT".equals(contract.getStatus())) {
            throw new BusinessException("只有草稿状态的合同可以提交");
        }
        
        contract.setStatus("PENDING_APPROVAL");
        contract.setSubmitTime(LocalDateTime.now());
        contractMapper.updateById(contract);
        
        return true;
    }
    
    @Transactional
    public boolean approveContract(Long id, Boolean approved, String remark, Long approverId, String approverName) {
        Contract contract = contractMapper.selectById(id);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        
        if (!"PENDING_APPROVAL".equals(contract.getStatus())) {
            throw new BusinessException("只有待审批状态的合同可以审批");
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        ContractApproval approval = new ContractApproval();
        approval.setContractId(id);
        approval.setContractNo(contract.getContractNo());
        approval.setApprovalLevel(1);
        approval.setApproverId(approverId);
        approval.setApproverName(approverName);
        approval.setApprovalStatus(approved ? "APPROVED" : "REJECTED");
        approval.setApprovalRemark(remark);
        approval.setApprovalTime(now);
        approval.setSort(1);
        contractApprovalMapper.insert(approval);
        
        if (approved) {
            contract.setStatus("APPROVED");
        } else {
            contract.setStatus("REJECTED");
        }
        contract.setApproveTime(now);
        contract.setApproveBy(approverId);
        contract.setApproveRemark(remark);
        contractMapper.updateById(contract);
        
        return true;
    }
    
    @Transactional
    public boolean archiveContract(Long id) {
        Contract contract = contractMapper.selectById(id);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        
        if (!"APPROVED".equals(contract.getStatus())) {
            throw new BusinessException("只有已审批状态的合同可以归档");
        }
        
        contract.setStatus("ARCHIVED");
        contractMapper.updateById(contract);
        
        return true;
    }
    
    @Transactional
    public Long changeContract(Long id, ContractChange change, List<ContractChangeGoods> newGoodsList, Contract updatedContract) {
        Contract contract = contractMapper.selectById(id);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        
        if (!"APPROVED".equals(contract.getStatus()) && !"ARCHIVED".equals(contract.getStatus())) {
            throw new BusinessException("只有已审批或已归档的合同可以变更");
        }
        
        change.setContractId(id);
        change.setContractNo(contract.getContractNo());
        change.setBeforeVersion(contract.getVersion());
        change.setAfterVersion(contract.getVersion() + 1);
        change.setStatus("PENDING_APPROVAL");
        change.setSubmitTime(LocalDateTime.now());
        contractChangeMapper.insert(change);
        
        if (newGoodsList != null && !newGoodsList.isEmpty()) {
            int goodsNo = 1;
            for (ContractChangeGoods goods : newGoodsList) {
                goods.setContractChangeId(change.getId());
                goods.setContractId(id);
                goods.setContractNo(contract.getContractNo());
                goods.setGoodsNo(goodsNo++);
                contractChangeGoodsMapper.insert(goods);
            }
        }
        
        contract.setStatus("CHANGE_PENDING");
        contractMapper.updateById(contract);
        
        return change.getId();
    }
    
    public List<ContractChangeGoods> getChangeGoods(Long changeId) {
        return contractChangeGoodsMapper.selectList(new LambdaQueryWrapper<ContractChangeGoods>()
                .eq(ContractChangeGoods::getContractChangeId, changeId)
                .orderByAsc(ContractChangeGoods::getGoodsNo));
    }
    
    @Transactional
    public boolean approveContractChange(Long changeId, Boolean approved, String remark, Long approverId, String approverName) {
        ContractChange change = contractChangeMapper.selectById(changeId);
        if (change == null) {
            throw new BusinessException("变更记录不存在");
        }
        
        if (!"PENDING_APPROVAL".equals(change.getStatus())) {
            throw new BusinessException("该变更已处理");
        }
        
        Contract contract = contractMapper.selectById(change.getContractId());
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        ContractApproval approval = new ContractApproval();
        approval.setContractId(change.getContractId());
        approval.setContractNo(change.getContractNo());
        approval.setApprovalLevel(1);
        approval.setApproverId(approverId);
        approval.setApproverName(approverName);
        approval.setApprovalStatus(approved ? "APPROVED" : "REJECTED");
        approval.setApprovalRemark(remark);
        approval.setApprovalTime(now);
        approval.setSort(1);
        contractApprovalMapper.insert(approval);
        
        change.setStatus(approved ? "APPROVED" : "REJECTED");
        change.setApproveTime(now);
        change.setApproveBy(approverId);
        change.setApproveRemark(remark);
        contractChangeMapper.updateById(change);
        
        if (approved) {
            contract.setVersion(change.getAfterVersion());
            contract.setStatus("APPROVED");
            contractMapper.updateById(contract);
            
            List<ContractChangeGoods> changeGoodsList = contractChangeGoodsMapper.selectList(
                    new LambdaQueryWrapper<ContractChangeGoods>()
                            .eq(ContractChangeGoods::getContractChangeId, changeId)
                            .orderByAsc(ContractChangeGoods::getGoodsNo));
            
            if (!changeGoodsList.isEmpty()) {
                contractGoodsMapper.delete(new LambdaQueryWrapper<ContractGoods>()
                        .eq(ContractGoods::getContractId, contract.getId()));
                
                for (ContractChangeGoods changeGoods : changeGoodsList) {
                    ContractGoods newGoods = new ContractGoods();
                    newGoods.setContractId(contract.getId());
                    newGoods.setContractNo(contract.getContractNo());
                    newGoods.setGoodsNo(changeGoods.getGoodsNo());
                    newGoods.setGoodsName(changeGoods.getGoodsName());
                    newGoods.setGoodsNameEn(changeGoods.getGoodsNameEn());
                    newGoods.setGoodsSpec(changeGoods.getGoodsSpec());
                    newGoods.setHsCode(changeGoods.getHsCode());
                    newGoods.setUnit(changeGoods.getUnit());
                    newGoods.setQuantity(changeGoods.getQuantity());
                    newGoods.setUnitPrice(changeGoods.getUnitPrice());
                    newGoods.setTotalAmount(changeGoods.getTotalAmount());
                    newGoods.setCurrency(changeGoods.getCurrency());
                    newGoods.setOriginCountry(changeGoods.getOriginCountry());
                    newGoods.setDestinationCountry(changeGoods.getDestinationCountry());
                    newGoods.setRemark(changeGoods.getRemark());
                    contractGoodsMapper.insert(newGoods);
                }
            }
        } else {
            contract.setStatus("APPROVED");
            contractMapper.updateById(contract);
        }
        
        return true;
    }
    
    public List<ContractChange> getContractChanges(Long contractId) {
        return contractChangeMapper.selectList(new LambdaQueryWrapper<ContractChange>()
                .eq(ContractChange::getContractId, contractId)
                .orderByDesc(ContractChange::getCreateTime));
    }
    
    public ContractChange getChangeById(Long changeId) {
        return contractChangeMapper.selectById(changeId);
    }
}
