package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
public class Permission extends BaseEntity {
    private Long parentId;
    private String permissionName;
    private String permissionCode;
    private String permissionType;
    private String path;
    private String component;
    private String icon;
    private Integer sort;
    private Integer status;
}
