package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("regulation_country")
public class RegulationCountry extends BaseEntity {
    private String countryCode;
    private String countryName;
    private String region;
    
    private String description;
    private String warningLevel;
    private String status;
    private String remark;
}
