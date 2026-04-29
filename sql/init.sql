-- 创建数据库
CREATE DATABASE IF NOT EXISTS import_export_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE import_export_system;

-- ============================================
-- 系统管理表
-- ============================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像',
    status INT DEFAULT 1 COMMENT '状态：0禁用，1启用',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL COMMENT '角色编码',
    description VARCHAR(255) COMMENT '描述',
    status INT DEFAULT 1 COMMENT '状态：0禁用，1启用',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 权限表
CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
    permission_name VARCHAR(50) NOT NULL COMMENT '权限名称',
    permission_code VARCHAR(100) COMMENT '权限编码',
    permission_type VARCHAR(20) COMMENT '权限类型：menu菜单，button按钮',
    path VARCHAR(255) COMMENT '路由路径',
    component VARCHAR(255) COMMENT '组件路径',
    icon VARCHAR(100) COMMENT '图标',
    sort INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态：0禁用，1启用',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_permission (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ============================================
-- 合同管理表
-- ============================================

-- 进出口合同表
CREATE TABLE IF NOT EXISTS import_export_contract (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    contract_no VARCHAR(50) NOT NULL COMMENT '合同编号',
    contract_name VARCHAR(200) NOT NULL COMMENT '合同名称',
    contract_type VARCHAR(20) COMMENT '合同类型：IMPORT进口，EXPORT出口',
    trade_type VARCHAR(20) COMMENT '贸易类型：一般贸易、加工贸易等',
    trade_mode VARCHAR(20) COMMENT '贸易方式：FOB、CIF、CFR等',
    party_a VARCHAR(200) COMMENT '甲方',
    party_a_contact VARCHAR(50) COMMENT '甲方联系人',
    party_a_phone VARCHAR(20) COMMENT '甲方联系电话',
    party_b VARCHAR(200) COMMENT '乙方',
    party_b_contact VARCHAR(50) COMMENT '乙方联系人',
    party_b_phone VARCHAR(20) COMMENT '乙方联系电话',
    sign_date DATE COMMENT '签订日期',
    effective_date DATE COMMENT '生效日期',
    expiry_date DATE COMMENT '到期日期',
    currency VARCHAR(10) COMMENT '货币：CNY、USD、EUR等',
    total_amount DECIMAL(18,2) COMMENT '总金额',
    delivery_term VARCHAR(50) COMMENT '交货条款',
    delivery_place VARCHAR(200) COMMENT '交货地点',
    payment_method VARCHAR(50) COMMENT '付款方式',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态：DRAFT草稿，PENDING_APPROVAL待审批，APPROVED已审批，REJECTED已驳回，ARCHIVED已归档，CHANGE_PENDING变更中',
    submit_time DATETIME COMMENT '提交时间',
    approve_time DATETIME COMMENT '审批时间',
    approve_by BIGINT COMMENT '审批人',
    approve_remark VARCHAR(500) COMMENT '审批备注',
    version INT DEFAULT 1 COMMENT '版本号',
    remark VARCHAR(500) COMMENT '备注',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_contract_no (contract_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='进出口合同表';

-- 合同商品明细表
CREATE TABLE IF NOT EXISTS contract_goods (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    contract_id BIGINT NOT NULL COMMENT '合同ID',
    contract_no VARCHAR(50) COMMENT '合同编号',
    goods_no INT COMMENT '商品序号',
    goods_name VARCHAR(200) COMMENT '商品名称',
    goods_name_en VARCHAR(200) COMMENT '商品英文名称',
    goods_spec VARCHAR(200) COMMENT '商品规格',
    hs_code VARCHAR(20) COMMENT 'HS编码',
    unit VARCHAR(20) COMMENT '计量单位',
    quantity DECIMAL(18,4) COMMENT '数量',
    unit_price DECIMAL(18,4) COMMENT '单价',
    total_amount DECIMAL(18,2) COMMENT '总金额',
    currency VARCHAR(10) COMMENT '货币',
    origin_country VARCHAR(50) COMMENT '原产国',
    destination_country VARCHAR(50) COMMENT '目的国',
    remark VARCHAR(500) COMMENT '备注',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_contract_id (contract_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同商品明细表';

-- 合同变更记录表
CREATE TABLE IF NOT EXISTS contract_change (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    contract_id BIGINT NOT NULL COMMENT '合同ID',
    contract_no VARCHAR(50) COMMENT '合同编号',
    before_version INT COMMENT '变更前版本',
    after_version INT COMMENT '变更后版本',
    change_type VARCHAR(50) COMMENT '变更类型',
    change_reason VARCHAR(500) COMMENT '变更原因',
    change_content TEXT COMMENT '变更内容',
    status VARCHAR(20) DEFAULT 'PENDING_APPROVAL' COMMENT '状态：PENDING_APPROVAL待审批，APPROVED已通过，REJECTED已驳回',
    submit_time DATETIME COMMENT '提交时间',
    approve_time DATETIME COMMENT '审批时间',
    approve_by BIGINT COMMENT '审批人',
    approve_remark VARCHAR(500) COMMENT '审批备注',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_contract_id (contract_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同变更记录表';

-- 合同变更商品临时表（变更审批通过前商品暂存于此）
CREATE TABLE IF NOT EXISTS contract_change_goods (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    contract_change_id BIGINT NOT NULL COMMENT '变更记录ID',
    contract_id BIGINT NOT NULL COMMENT '合同ID',
    contract_no VARCHAR(50) COMMENT '合同编号',
    goods_no INT COMMENT '商品序号',
    goods_name VARCHAR(200) COMMENT '商品名称',
    goods_name_en VARCHAR(200) COMMENT '商品英文名称',
    goods_spec VARCHAR(200) COMMENT '商品规格',
    hs_code VARCHAR(20) COMMENT 'HS编码',
    unit VARCHAR(20) COMMENT '计量单位',
    quantity DECIMAL(18,4) COMMENT '数量',
    unit_price DECIMAL(18,4) COMMENT '单价',
    total_amount DECIMAL(18,2) COMMENT '总金额',
    currency VARCHAR(10) COMMENT '货币',
    origin_country VARCHAR(50) COMMENT '原产国',
    destination_country VARCHAR(50) COMMENT '目的国',
    remark VARCHAR(500) COMMENT '备注',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_contract_change_id (contract_change_id),
    KEY idx_contract_id (contract_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同变更商品临时表';

-- 合同审批记录表
CREATE TABLE IF NOT EXISTS contract_approval (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    contract_id BIGINT NOT NULL COMMENT '合同ID',
    contract_no VARCHAR(50) COMMENT '合同编号',
    approval_level INT COMMENT '审批级别',
    approver_id BIGINT COMMENT '审批人ID',
    approver_name VARCHAR(50) COMMENT '审批人名称',
    approval_status VARCHAR(20) COMMENT '审批状态：APPROVED通过，REJECTED驳回',
    approval_remark VARCHAR(500) COMMENT '审批备注',
    approval_time DATETIME COMMENT '审批时间',
    sort INT COMMENT '排序',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_contract_id (contract_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同审批记录表';

-- ============================================
-- 报关管理表
-- ============================================

-- 报关单表
CREATE TABLE IF NOT EXISTS customs_declaration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    contract_id BIGINT COMMENT '合同ID',
    contract_no VARCHAR(50) COMMENT '合同编号',
    declaration_no VARCHAR(50) NOT NULL COMMENT '报关单编号',
    declaration_type VARCHAR(20) COMMENT '报关类型：IMPORT进口，EXPORT出口',
    trade_type VARCHAR(20) COMMENT '贸易类型',
    trade_mode VARCHAR(20) COMMENT '贸易方式',
    customs_code VARCHAR(20) COMMENT '海关代码',
    customs_name VARCHAR(100) COMMENT '海关名称',
    consignee VARCHAR(200) COMMENT '收货人',
    consignor VARCHAR(200) COMMENT '发货人',
    declarant VARCHAR(50) COMMENT '申报人',
    declarant_phone VARCHAR(20) COMMENT '申报人电话',
    declare_date DATE COMMENT '申报日期',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态：DRAFT草稿，SUBMITTED已提交，IN_PROGRESS申报中，RELEASED已放行，REJECTED已退回',
    declaration_status VARCHAR(20) COMMENT '报关状态：PENDING_SUBMIT待提交，IN_PROGRESS申报中，RELEASED已放行，INSPECTING查验中',
    transport_mode VARCHAR(20) COMMENT '运输方式：SEA海运，AIR空运，LAND陆运',
    transport_name VARCHAR(100) COMMENT '运输工具名称',
    voyage_no VARCHAR(50) COMMENT '航次号',
    bill_no VARCHAR(50) COMMENT '提单号',
    loading_port VARCHAR(50) COMMENT '装货港',
    unloading_port VARCHAR(50) COMMENT '卸货港',
    destination_port VARCHAR(50) COMMENT '目的港',
    currency VARCHAR(10) COMMENT '货币',
    total_amount DECIMAL(18,2) COMMENT '总金额',
    total_tax DECIMAL(18,2) COMMENT '总税费',
    submit_time DATETIME COMMENT '提交时间',
    release_time DATETIME COMMENT '放行时间',
    release_no VARCHAR(50) COMMENT '放行编号',
    inspection_status VARCHAR(20) COMMENT '查验状态：NONE无需查验，IN_PROGRESS查验中，COMPLETED已完成',
    inspection_time DATETIME COMMENT '查验时间',
    inspection_remark VARCHAR(500) COMMENT '查验备注',
    remark VARCHAR(500) COMMENT '备注',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_declaration_no (declaration_no),
    KEY idx_contract_id (contract_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报关单表';

-- 报关单商品明细表
CREATE TABLE IF NOT EXISTS declaration_goods (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    declaration_id BIGINT NOT NULL COMMENT '报关单ID',
    declaration_no VARCHAR(50) COMMENT '报关单编号',
    contract_goods_id BIGINT COMMENT '合同商品ID',
    goods_no INT COMMENT '商品序号',
    goods_name VARCHAR(200) COMMENT '商品名称',
    goods_name_en VARCHAR(200) COMMENT '商品英文名称',
    goods_spec VARCHAR(200) COMMENT '商品规格',
    hs_code VARCHAR(20) COMMENT 'HS编码',
    hs_code_status VARCHAR(20) COMMENT 'HS编码状态：PENDING_VERIFY待校验，VERIFIED已校验，INVALID无效',
    hs_code_remark VARCHAR(500) COMMENT 'HS编码校验备注',
    unit VARCHAR(20) COMMENT '计量单位',
    customs_unit VARCHAR(20) COMMENT '海关计量单位',
    quantity DECIMAL(18,4) COMMENT '数量',
    customs_quantity DECIMAL(18,4) COMMENT '海关数量',
    unit_price DECIMAL(18,4) COMMENT '单价',
    total_amount DECIMAL(18,2) COMMENT '总金额',
    currency VARCHAR(10) COMMENT '货币',
    origin_country VARCHAR(50) COMMENT '原产国',
    destination_country VARCHAR(50) COMMENT '目的国',
    tax_type VARCHAR(20) COMMENT '税种',
    tax_rate DECIMAL(8,4) COMMENT '税率',
    tax_amount DECIMAL(18,2) COMMENT '税额',
    remark VARCHAR(500) COMMENT '备注',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_declaration_id (declaration_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报关单商品明细表';

-- 报关单附件表
CREATE TABLE IF NOT EXISTS declaration_attachment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    declaration_id BIGINT NOT NULL COMMENT '报关单ID',
    declaration_no VARCHAR(50) COMMENT '报关单编号',
    attachment_type VARCHAR(50) COMMENT '附件类型：INVOICE发票，PACKING_LIST装箱单，BILL_OF_LADING提单，CERTIFICATE_OF_ORIGIN原产地证，OTHER其他',
    attachment_name VARCHAR(200) COMMENT '附件名称',
    attachment_path VARCHAR(500) COMMENT '附件路径',
    file_size BIGINT COMMENT '文件大小（字节）',
    file_type VARCHAR(50) COMMENT '文件类型',
    remark VARCHAR(500) COMMENT '备注',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_declaration_id (declaration_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报关单附件表';

-- ============================================
-- 物流跟踪表
-- ============================================

-- 物流单表
CREATE TABLE IF NOT EXISTS logistics_shipment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    contract_id BIGINT COMMENT '合同ID',
    contract_no VARCHAR(50) COMMENT '合同编号',
    declaration_id BIGINT COMMENT '报关单ID',
    declaration_no VARCHAR(50) COMMENT '报关单编号',
    shipment_no VARCHAR(50) NOT NULL COMMENT '物流单编号',
    transport_mode VARCHAR(20) COMMENT '运输方式：SEA海运，AIR空运，LAND陆运',
    transport_company VARCHAR(200) COMMENT '运输公司',
    transport_contact VARCHAR(50) COMMENT '运输联系人',
    transport_phone VARCHAR(20) COMMENT '运输联系电话',
    booking_no VARCHAR(50) COMMENT '订舱号',
    container_no VARCHAR(50) COMMENT '集装箱号',
    seal_no VARCHAR(50) COMMENT '封条号',
    vessel_name VARCHAR(100) COMMENT '船名',
    voyage_no VARCHAR(50) COMMENT '航次号',
    flight_no VARCHAR(50) COMMENT '航班号',
    waybill_no VARCHAR(50) COMMENT '运单号',
    loading_port VARCHAR(50) COMMENT '装货港',
    unloading_port VARCHAR(50) COMMENT '卸货港',
    destination VARCHAR(200) COMMENT '目的地',
    estimated_departure_date DATE COMMENT '预计离港日期',
    actual_departure_date DATE COMMENT '实际离港日期',
    estimated_arrival_date DATE COMMENT '预计到港日期',
    actual_arrival_date DATE COMMENT '实际到港日期',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING待处理，BOOKED已订舱，IN_TRANSIT运输中，ARRIVED已到达，DELIVERED已送达，COMPLETED已完成',
    current_location VARCHAR(200) COMMENT '当前位置',
    delay_days INT DEFAULT 0 COMMENT '延误天数',
    delay_reason VARCHAR(500) COMMENT '延误原因',
    has_alert TINYINT(1) DEFAULT 0 COMMENT '是否有预警',
    alert_type VARCHAR(20) COMMENT '预警类型',
    remark VARCHAR(500) COMMENT '备注',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_shipment_no (shipment_no),
    KEY idx_contract_id (contract_id),
    KEY idx_declaration_id (declaration_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流单表';

-- 物流节点表
CREATE TABLE IF NOT EXISTS logistics_node (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    shipment_id BIGINT NOT NULL COMMENT '物流单ID',
    shipment_no VARCHAR(50) COMMENT '物流单编号',
    node_type VARCHAR(50) COMMENT '节点类型：BOOKING订舱，PICKUP提箱，LOADING装船，DEPARTURE离港，ARRIVAL到港，UNLOADING卸船，DELIVERY提货，DELIVERED送达',
    node_name VARCHAR(50) COMMENT '节点名称',
    node_code VARCHAR(20) COMMENT '节点编码',
    plan_time DATETIME COMMENT '计划时间',
    actual_time DATETIME COMMENT '实际时间',
    location VARCHAR(200) COMMENT '地点',
    operator VARCHAR(50) COMMENT '操作人',
    operator_phone VARCHAR(20) COMMENT '操作人电话',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING待处理，IN_PROGRESS进行中，COMPLETED已完成',
    remark VARCHAR(500) COMMENT '备注',
    sort INT COMMENT '排序',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_shipment_id (shipment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流节点表';

-- 物流预警表
CREATE TABLE IF NOT EXISTS logistics_alert (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    shipment_id BIGINT NOT NULL COMMENT '物流单ID',
    shipment_no VARCHAR(50) COMMENT '物流单编号',
    alert_type VARCHAR(50) COMMENT '预警类型：DELAY延误，ARRIVAL_SOON即将到达，TEMPERATURE温度异常，DAMAGE货损，OTHER其他',
    alert_level VARCHAR(20) COMMENT '预警级别：LOW低，MEDIUM中，HIGH高',
    alert_title VARCHAR(200) COMMENT '预警标题',
    alert_content TEXT COMMENT '预警内容',
    alert_time DATETIME COMMENT '预警时间',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING待处理，HANDLED已处理',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人名称',
    handle_time DATETIME COMMENT '处理时间',
    handle_remark VARCHAR(500) COMMENT '处理备注',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_shipment_id (shipment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流预警表';

-- ============================================
-- 初始化数据
-- ============================================

-- 插入默认角色
INSERT INTO sys_role (role_name, role_code, description, status) VALUES
('超级管理员', 'SUPER_ADMIN', '系统超级管理员，拥有所有权限', 1),
('系统管理员', 'ADMIN', '系统管理员', 1),
('合同管理员', 'CONTRACT_ADMIN', '合同管理权限', 1),
('报关员', 'CUSTOMS_OFFICER', '报关操作权限', 1),
('物流专员', 'LOGISTICS_STAFF', '物流跟踪权限', 1),
('普通用户', 'USER', '普通用户，只读权限', 1);

-- 插入默认用户（密码：admin123）
INSERT INTO sys_user (username, password, nickname, phone, email, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', '13800138000', 'admin@example.com', 1);

-- 插入用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);
