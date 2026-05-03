package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_contact")
public class CrmContact extends BaseEntity {
    private String businessType;
    private Long businessId;
    private String businessCode;
    private String contactName;
    private String contactNameEn;
    private String gender;
    private String position;
    private String department;
    private String phone;
    private String mobile;
    private String email;
    private String fax;
    private String wechat;
    private String whatsapp;
    private String skype;
    private String linkedin;
    private Integer sort;
    private String status;
    private String remark;
}
