package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_forwarder")
public class CrmForwarder extends BaseEntity {
    private String forwarderCode;
    private String forwarderName;
    private String forwarderType;
    private String country;
    private String province;
    private String city;
    private String address;
    private String zipCode;
    private String contactPerson;
    private String contactPhone;
    private String contactEmail;
    private String contactFax;
    private String serviceTypes;
    private String transportModes;
    private String mainRoutes;
    private String certification;
    private LocalDate firstCooperationDate;
    private LocalDate lastCooperationDate;
    private Integer totalShipments;
    private String status;
    private String remark;
    private Long ownerId;
    private String ownerName;
}
