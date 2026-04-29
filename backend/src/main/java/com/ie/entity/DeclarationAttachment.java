package com.ie.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("declaration_attachment")
public class DeclarationAttachment extends BaseEntity {
    private Long declarationId;
    private String declarationNo;
    private String attachmentType;
    private String attachmentName;
    private String attachmentPath;
    private Long fileSize;
    private String fileType;
    private String remark;
}
