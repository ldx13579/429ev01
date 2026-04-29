package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("logistics_shipment")
public class LogisticsShipment extends BaseEntity {
    private Long contractId;
    private String contractNo;
    private Long declarationId;
    private String declarationNo;
    
    private String shipmentNo;
    private String transportMode;
    private String transportCompany;
    private String transportContact;
    private String transportPhone;
    
    private String bookingNo;
    private String containerNo;
    private String sealNo;
    private String vesselName;
    private String voyageNo;
    private String flightNo;
    private String waybillNo;
    
    private String loadingPort;
    private String unloadingPort;
    private String destination;
    
    private LocalDate estimatedDepartureDate;
    private LocalDate actualDepartureDate;
    private LocalDate estimatedArrivalDate;
    private LocalDate actualArrivalDate;
    
    private String status;
    private String currentLocation;
    private Integer delayDays;
    private String delayReason;
    private Boolean hasAlert;
    private String alertType;
    
    private String remark;
    
    private BigDecimal freight;
    private BigDecimal freightCny;
    private BigDecimal insurance;
    private BigDecimal insuranceCny;
    private BigDecimal otherFees;
    private BigDecimal otherFeesCny;
    private BigDecimal totalFees;
    private BigDecimal totalFeesCny;
    private String costCurrency;
    private BigDecimal costExchangeRate;
}
