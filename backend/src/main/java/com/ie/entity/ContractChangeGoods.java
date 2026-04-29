package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("contract_change_goods")
public class ContractChangeGoods extends BaseEntity {
    private Long contractChangeId;
    private Long contractId;
    private String contractNo;
    private Integer goodsNo;
    private String goodsName;
    private String goodsNameEn;
    private String goodsSpec;
    private String hsCode;
    private String unit;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private String currency;
    private String originCountry;
    private String destinationCountry;
    private String remark;
}
