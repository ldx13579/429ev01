package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("logistics_node")
public class LogisticsNode extends BaseEntity {
    private Long shipmentId;
    private String shipmentNo;
    
    private String nodeType;
    private String nodeName;
    private String nodeCode;
    
    private LocalDateTime planTime;
    private LocalDateTime actualTime;
    
    private String location;
    private String operator;
    private String operatorPhone;
    
    private String status;
    private String remark;
    private Integer sort;
}
