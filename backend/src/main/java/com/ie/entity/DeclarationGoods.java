package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("declaration_goods")
public class DeclarationGoods extends BaseEntity {
    private Long declarationId;
    private String declarationNo;
    private Long contractGoodsId;
    
    private Integer goodsNo;
    private String goodsName;
    private String goodsNameEn;
    private String goodsSpec;
    private String hsCode;
    private String hsCodeStatus;
    private String hsCodeRemark;
    private String unit;
    private String customsUnit;
    private BigDecimal quantity;
    private BigDecimal customsQuantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private String currency;
    private String originCountry;
    private String destinationCountry;
    private String taxType;
    private BigDecimal taxRate;
    private BigDecimal taxAmount;
    private String remark;
}
