-- ============================================
-- 数据库升级脚本 - 新增功能模块
-- 报关耗时统计、法规库、风险扫描、汇率监控
-- ============================================

-- ============================================
-- 报关耗时统计表
-- ============================================

-- 报关单时间线表
CREATE TABLE IF NOT EXISTS customs_declaration_timeline (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    declaration_id BIGINT NOT NULL COMMENT '报关单ID',
    declaration_no VARCHAR(50) COMMENT '报关单编号',
    customs_code VARCHAR(20) COMMENT '关区代码',
    customs_name VARCHAR(100) COMMENT '关区名称',
    
    submit_time DATETIME COMMENT '提交时间',
    submit_duration BIGINT COMMENT '提交耗时(分钟)',
    
    inspection_start_time DATETIME COMMENT '查验开始时间',
    inspection_end_time DATETIME COMMENT '查验结束时间',
    inspection_duration BIGINT COMMENT '查验耗时(分钟)',
    
    review_start_time DATETIME COMMENT '审单开始时间',
    review_end_time DATETIME COMMENT '审单结束时间',
    review_duration BIGINT COMMENT '审单耗时(分钟)',
    
    release_time DATETIME COMMENT '放行时间',
    total_duration BIGINT COMMENT '总耗时(分钟)',
    
    inspection_type VARCHAR(20) COMMENT '查验类型：NORMAL普通查验，DETAILED详细查验',
    inspection_result VARCHAR(20) COMMENT '查验结果：PASSED通过，REJECTED驳回',
    status VARCHAR(20) COMMENT '状态：IN_PROGRESS进行中，COMPLETED已完成',
    remark VARCHAR(500) COMMENT '备注',
    
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    
    UNIQUE KEY uk_declaration_id (declaration_id),
    KEY idx_customs_code (customs_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报关单时间线表';

-- 口岸统计分析表
CREATE TABLE IF NOT EXISTS customs_port_stat (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    customs_code VARCHAR(20) NOT NULL COMMENT '关区代码',
    customs_name VARCHAR(100) COMMENT '关区名称',
    province VARCHAR(50) COMMENT '省份',
    city VARCHAR(50) COMMENT '城市',
    
    total_declarations INT DEFAULT 0 COMMENT '总报关单数',
    released_count INT DEFAULT 0 COMMENT '已放行数量',
    inspection_count INT DEFAULT 0 COMMENT '查验数量',
    rejected_count INT DEFAULT 0 COMMENT '驳回数量',
    
    avg_submit_duration DECIMAL(18,2) COMMENT '平均提交耗时(分钟)',
    avg_inspection_duration DECIMAL(18,2) COMMENT '平均查验耗时(分钟)',
    avg_review_duration DECIMAL(18,2) COMMENT '平均审单耗时(分钟)',
    avg_total_duration DECIMAL(18,2) COMMENT '平均总耗时(分钟)',
    
    max_submit_duration DECIMAL(18,2) COMMENT '最长提交耗时(分钟)',
    max_inspection_duration DECIMAL(18,2) COMMENT '最长查验耗时(分钟)',
    max_total_duration DECIMAL(18,2) COMMENT '最长总耗时(分钟)',
    
    inspection_rate DECIMAL(5,2) COMMENT '查验率(%)',
    rejection_rate DECIMAL(5,2) COMMENT '驳回率(%)',
    efficiency_score DECIMAL(5,2) COMMENT '效率评分(0-100)',
    
    heat_level VARCHAR(10) COMMENT '热力等级：GREEN绿色，YELLOW黄色，RED红色',
    heat_color VARCHAR(20) COMMENT '热力颜色',
    
    stat_date DATE COMMENT '统计日期',
    stat_period VARCHAR(50) COMMENT '统计周期',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    KEY idx_customs_code (customs_code),
    KEY idx_stat_date (stat_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='口岸统计分析表';

-- ============================================
-- 法规库与风险扫描表
-- ============================================

-- 出口国法规表
CREATE TABLE IF NOT EXISTS regulation_country (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    country_code VARCHAR(20) COMMENT '国家代码',
    country_name VARCHAR(100) COMMENT '国家名称',
    region VARCHAR(50) COMMENT '地区：ASIA亚洲，EUROPE欧洲，AMERICA美洲，AFRICA非洲',
    
    description VARCHAR(500) COMMENT '法规描述',
    warning_level VARCHAR(20) COMMENT '警告等级：LOW低，MEDIUM中，HIGH高',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    remark VARCHAR(500) COMMENT '备注',
    
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    
    UNIQUE KEY uk_country_code (country_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出口国法规表';

-- HS编码规则表
CREATE TABLE IF NOT EXISTS regulation_hs_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    country_id BIGINT COMMENT '国家ID',
    country_code VARCHAR(20) COMMENT '国家代码',
    country_name VARCHAR(100) COMMENT '国家名称',
    
    hs_code VARCHAR(20) COMMENT 'HS编码',
    hs_code_start VARCHAR(20) COMMENT 'HS编码范围起始',
    hs_code_end VARCHAR(20) COMMENT 'HS编码范围结束',
    goods_name VARCHAR(200) COMMENT '商品名称',
    
    rule_type VARCHAR(50) COMMENT '规则类型：CERTIFICATION认证，LABELING标签，DOCUMENTATION单证，QUOTA配额，PROHIBITION禁止',
    rule_code VARCHAR(50) COMMENT '规则编号',
    rule_name VARCHAR(100) COMMENT '规则名称',
    rule_description VARCHAR(500) COMMENT '规则描述',
    
    requirement_type VARCHAR(50) COMMENT '要求类型',
    requirement_content TEXT COMMENT '要求内容',
    penalty_description VARCHAR(500) COMMENT '处罚说明',
    
    risk_level VARCHAR(20) COMMENT '风险等级：LOW低，MEDIUM中，HIGH高',
    suggest_action VARCHAR(500) COMMENT '建议措施',
    
    effective_date DATE COMMENT '生效日期',
    expiry_date DATE COMMENT '失效日期',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    remark VARCHAR(500) COMMENT '备注',
    
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    
    KEY idx_country_id (country_id),
    KEY idx_hs_code (hs_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='HS编码规则表';

-- 敏感词表
CREATE TABLE IF NOT EXISTS regulation_sensitive_word (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    country_id BIGINT COMMENT '国家ID',
    country_code VARCHAR(20) COMMENT '国家代码',
    country_name VARCHAR(100) COMMENT '国家名称',
    
    word_type VARCHAR(50) COMMENT '敏感词类型：POLITICAL政治，RELIGIOUS宗教，COUNTRY国家，PRODUCT产品，OTHER其他',
    sensitive_word VARCHAR(100) COMMENT '敏感词',
    sensitive_word_en VARCHAR(100) COMMENT '敏感词英文',
    regex_pattern VARCHAR(200) COMMENT '正则表达式',
    
    match_scope VARCHAR(50) COMMENT '匹配范围：INVOICE发票，PACKING_LIST装箱单，CONTRACT合同，ALL全部',
    risk_level VARCHAR(20) COMMENT '风险等级：LOW低，MEDIUM中，HIGH高',
    risk_description VARCHAR(500) COMMENT '风险描述',
    suggest_replacement VARCHAR(200) COMMENT '建议替换词',
    suggest_action VARCHAR(500) COMMENT '建议措施',
    
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    remark VARCHAR(500) COMMENT '备注',
    
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    
    KEY idx_country_id (country_id),
    KEY idx_word_type (word_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感词表';

-- 报关风险扫描表
CREATE TABLE IF NOT EXISTS declaration_risk_scan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    declaration_id BIGINT COMMENT '报关单ID',
    declaration_no VARCHAR(50) COMMENT '报关单编号',
    contract_no VARCHAR(50) COMMENT '合同编号',
    destination_country VARCHAR(100) COMMENT '目的国',
    
    country_id BIGINT COMMENT '国家ID',
    country_name VARCHAR(100) COMMENT '国家名称',
    
    total_risks INT DEFAULT 0 COMMENT '总风险数',
    high_risks INT DEFAULT 0 COMMENT '高风险数',
    medium_risks INT DEFAULT 0 COMMENT '中风险数',
    low_risks INT DEFAULT 0 COMMENT '低风险数',
    
    scan_status VARCHAR(20) COMMENT '扫描状态：PENDING待扫描，IN_PROGRESS扫描中，COMPLETED已完成',
    result_status VARCHAR(20) COMMENT '结果状态：PASSED通过，CAUTION注意，WARNING警告，BLOCKED阻止',
    suggest_action VARCHAR(500) COMMENT '建议措施',
    
    scanned_by VARCHAR(50) COMMENT '扫描人',
    scanned_by_id BIGINT COMMENT '扫描人ID',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    KEY idx_declaration_id (declaration_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报关风险扫描表';

-- 报关风险明细表
CREATE TABLE IF NOT EXISTS declaration_risk_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    scan_id BIGINT COMMENT '扫描ID',
    declaration_id BIGINT COMMENT '报关单ID',
    declaration_no VARCHAR(50) COMMENT '报关单编号',
    
    risk_type VARCHAR(50) COMMENT '风险类型：HS_RULE HS规则，SENSITIVE_WORD敏感词，DOCUMENT单证',
    risk_source VARCHAR(50) COMMENT '风险来源：REGULATION法规，MANUAL人工',
    risk_level VARCHAR(20) COMMENT '风险等级：LOW低，MEDIUM中，HIGH高',
    
    rule_type VARCHAR(50) COMMENT '规则类型',
    rule_id BIGINT COMMENT '规则ID',
    rule_name VARCHAR(100) COMMENT '规则名称',
    
    sensitive_word VARCHAR(100) COMMENT '敏感词',
    matched_content VARCHAR(200) COMMENT '匹配内容',
    match_location VARCHAR(50) COMMENT '匹配位置',
    
    hs_code VARCHAR(20) COMMENT 'HS编码',
    goods_name VARCHAR(200) COMMENT '商品名称',
    
    risk_description VARCHAR(500) COMMENT '风险描述',
    suggest_action VARCHAR(500) COMMENT '建议措施',
    suggest_replacement VARCHAR(200) COMMENT '建议替换',
    
    is_ignored VARCHAR(10) COMMENT '是否忽略：Y是，N否',
    ignore_reason VARCHAR(500) COMMENT '忽略原因',
    is_modified VARCHAR(10) COMMENT '是否修改：Y是，N否',
    modified_content VARCHAR(500) COMMENT '修改内容',
    
    handler VARCHAR(50) COMMENT '处理人',
    handler_id BIGINT COMMENT '处理人ID',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    KEY idx_scan_id (scan_id),
    KEY idx_declaration_id (declaration_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报关风险明细表';

-- ============================================
-- 汇率监控与锁汇表
-- ============================================

-- 汇率记录表
CREATE TABLE IF NOT EXISTS exchange_rate (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    source_currency VARCHAR(10) NOT NULL COMMENT '源货币',
    target_currency VARCHAR(10) NOT NULL COMMENT '目标货币',
    currency_pair VARCHAR(20) COMMENT '货币对',
    
    buy_rate DECIMAL(18,6) COMMENT '买入价',
    sell_rate DECIMAL(18,6) COMMENT '卖出价',
    middle_rate DECIMAL(18,6) COMMENT '中间价',
    cash_buy_rate DECIMAL(18,6) COMMENT '现汇买入价',
    cash_sell_rate DECIMAL(18,6) COMMENT '现汇卖出价',
    
    rate_time DATETIME COMMENT '汇率时间',
    rate_date DATE COMMENT '汇率日期',
    data_source VARCHAR(50) COMMENT '数据来源：CENTRAL_BANK央行，BANK银行，API接口，MANUAL手动',
    
    daily_change DECIMAL(18,6) COMMENT '日变化',
    daily_change_percent DECIMAL(10,4) COMMENT '日变化百分比(%)',
    weekly_change_percent DECIMAL(10,4) COMMENT '周变化百分比(%)',
    monthly_change_percent DECIMAL(10,4) COMMENT '月变化百分比(%)',
    
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    
    KEY idx_currency_pair (currency_pair),
    KEY idx_rate_date (rate_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='汇率记录表';

-- 汇率监控配置表
CREATE TABLE IF NOT EXISTS exchange_rate_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    currency VARCHAR(10) NOT NULL COMMENT '货币',
    currency_name VARCHAR(50) COMMENT '货币名称',
    
    warning_threshold_percent DECIMAL(10,4) COMMENT '预警阈值(%)',
    critical_threshold_percent DECIMAL(10,4) COMMENT '紧急阈值(%)',
    
    target_rate DECIMAL(18,6) COMMENT '目标汇率',
    acceptable_range_min DECIMAL(18,6) COMMENT '可接受范围最小值',
    acceptable_range_max DECIMAL(18,6) COMMENT '可接受范围最大值',
    
    alert_level VARCHAR(20) COMMENT '提醒等级',
    alert_type VARCHAR(50) COMMENT '提醒类型',
    
    recipient_type VARCHAR(20) COMMENT '接收人类型',
    recipients VARCHAR(500) COMMENT '接收人列表',
    
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    remark VARCHAR(500) COMMENT '备注',
    
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    
    UNIQUE KEY uk_currency (currency)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='汇率监控配置表';

-- 汇率提醒表
CREATE TABLE IF NOT EXISTS exchange_rate_alert (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    currency VARCHAR(10) COMMENT '货币',
    currency_name VARCHAR(50) COMMENT '货币名称',
    
    alert_type VARCHAR(50) COMMENT '提醒类型：RATE_WARNING汇率预警，CRITICAL_WARNING紧急预警，BELOW_MIN_RATE低于下限，ABOVE_MAX_RATE高于上限',
    alert_level VARCHAR(20) COMMENT '提醒等级：WARNING警告，CRITICAL紧急',
    
    current_rate DECIMAL(18,6) COMMENT '当前汇率',
    previous_rate DECIMAL(18,6) COMMENT '上一周期汇率',
    change_amount DECIMAL(18,6) COMMENT '变化量',
    change_percent DECIMAL(10,4) COMMENT '变化百分比',
    
    threshold VARCHAR(100) COMMENT '阈值',
    trigger_condition VARCHAR(100) COMMENT '触发条件',
    
    contract_id BIGINT COMMENT '合同ID',
    contract_no VARCHAR(50) COMMENT '合同编号',
    contract_name VARCHAR(200) COMMENT '合同名称',
    contract_amount DECIMAL(18,2) COMMENT '合同金额',
    
    message TEXT COMMENT '消息内容',
    suggest_action VARCHAR(500) COMMENT '建议措施',
    
    status VARCHAR(20) COMMENT '状态：PENDING待提醒，TRIGGERED已触发，HANDLED已处理',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人姓名',
    handle_time DATETIME COMMENT '处理时间',
    handle_remark VARCHAR(500) COMMENT '处理备注',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    KEY idx_currency (currency),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='汇率提醒表';

-- 锁汇申请表
CREATE TABLE IF NOT EXISTS foreign_exchange_lock (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    lock_no VARCHAR(50) NOT NULL COMMENT '锁汇编号',
    
    contract_id BIGINT COMMENT '合同ID',
    contract_no VARCHAR(50) COMMENT '合同编号',
    contract_name VARCHAR(200) COMMENT '合同名称',
    
    currency VARCHAR(10) COMMENT '货币',
    currency_name VARCHAR(50) COMMENT '货币名称',
    
    contract_amount DECIMAL(18,2) COMMENT '合同金额',
    lock_amount DECIMAL(18,2) COMMENT '锁汇金额',
    
    lock_type VARCHAR(50) COMMENT '锁汇类型：FORWARD远期，SWAP掉期，OPTION期权',
    lock_direction VARCHAR(20) COMMENT '锁汇方向：BUY买入，SELL卖出',
    
    lock_rate DECIMAL(18,6) COMMENT '锁定汇率',
    market_rate DECIMAL(18,6) COMMENT '市场汇率',
    rate_difference DECIMAL(18,6) COMMENT '汇率差',
    
    start_date DATE COMMENT '起始日期',
    maturity_date DATE COMMENT '到期日期',
    delivery_date DATE COMMENT '交割日期',
    
    fee_amount DECIMAL(18,2) COMMENT '手续费金额',
    fee_currency VARCHAR(10) COMMENT '手续费货币',
    
    counterparty VARCHAR(200) COMMENT '对手方',
    counterparty_contact VARCHAR(50) COMMENT '对手方联系人',
    counterparty_phone VARCHAR(20) COMMENT '对手方电话',
    
    status VARCHAR(20) COMMENT '状态：PENDING_APPROVAL待审批，APPROVED已审批，REJECTED已驳回，CANCELLED已取消',
    execution_status VARCHAR(20) COMMENT '执行状态：PENDING待执行，READY已就绪，EXECUTED已执行，SETTLED已结算',
    
    final_rate DECIMAL(18,6) COMMENT '最终执行汇率',
    execute_time DATETIME COMMENT '执行时间',
    settle_amount DECIMAL(18,2) COMMENT '结算金额',
    
    profit_loss DECIMAL(18,2) COMMENT '盈亏金额',
    profit_loss_type VARCHAR(20) COMMENT '盈亏类型：PROFIT盈利，LOSS亏损',
    
    initiator VARCHAR(50) COMMENT '申请人',
    initiator_id BIGINT COMMENT '申请人ID',
    apply_time DATETIME COMMENT '申请时间',
    apply_remark VARCHAR(500) COMMENT '申请备注',
    
    approver VARCHAR(50) COMMENT '审批人',
    approver_id BIGINT COMMENT '审批人ID',
    approve_time DATETIME COMMENT '审批时间',
    approve_remark VARCHAR(500) COMMENT '审批备注',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    UNIQUE KEY uk_lock_no (lock_no),
    KEY idx_contract_id (contract_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='锁汇申请表';

-- ============================================
-- 初始化数据
-- ============================================

-- 插入主要国家法规
INSERT INTO regulation_country (country_code, country_name, region, description, warning_level, status) VALUES
('US', '美国', 'AMERICA', '北美自由贸易区，监管要求较高', 'MEDIUM', 'ACTIVE'),
('EU', '欧盟', 'EUROPE', '欧盟成员国，法规严格', 'HIGH', 'ACTIVE'),
('JP', '日本', 'ASIA', '日本，进口法规完善', 'MEDIUM', 'ACTIVE'),
('UK', '英国', 'EUROPE', '英国，脱欧后有特殊法规', 'MEDIUM', 'ACTIVE'),
('AU', '澳大利亚', 'OCEANIA', '澳大利亚，检疫要求严格', 'HIGH', 'ACTIVE'),
('CA', '加拿大', 'AMERICA', '加拿大，类似美国体系', 'MEDIUM', 'ACTIVE'),
('KR', '韩国', 'ASIA', '韩国，KC认证等', 'MEDIUM', 'ACTIVE'),
('DE', '德国', 'EUROPE', '德国，欧盟核心成员国', 'HIGH', 'ACTIVE'),
('FR', '法国', 'EUROPE', '法国，欧盟成员国', 'MEDIUM', 'ACTIVE'),
('NL', '荷兰', 'EUROPE', '荷兰，欧盟成员国，物流枢纽', 'MEDIUM', 'ACTIVE');

-- 插入敏感词示例
INSERT INTO regulation_sensitive_word (country_id, word_type, sensitive_word, sensitive_word_en, match_scope, risk_level, risk_description, suggest_action, status) VALUES
(1, 'POLITICAL', '台湾', 'Taiwan', 'ALL', 'HIGH', '敏感政治用语，涉及主权问题', '请使用"中国台湾地区"表述', 'ACTIVE'),
(1, 'POLITICAL', '香港', 'Hong Kong', 'ALL', 'HIGH', '敏感政治用语', '请使用"中国香港特别行政区"表述', 'ACTIVE'),
(1, 'PRODUCT', '武器', 'Weapon', 'ALL', 'HIGH', '敏感商品，需要特殊许可', '请确认是否需要相关许可文件', 'ACTIVE'),
(2, 'LABELING', 'MADE IN CHINA', 'Made in China', 'INVOICE', 'MEDIUM', '欧盟要求正确标注原产地', '请确保正确标注原产地信息', 'ACTIVE');

-- 插入汇率监控配置
INSERT INTO exchange_rate_config (currency, currency_name, warning_threshold_percent, critical_threshold_percent, target_rate, acceptable_range_min, acceptable_range_max, alert_level, status) VALUES
('USD', '美元', 1.0000, 2.0000, 7.2000, 7.0000, 7.4000, 'WARNING', 'ACTIVE'),
('EUR', '欧元', 1.0000, 2.0000, 7.8000, 7.5000, 8.1000, 'WARNING', 'ACTIVE'),
('GBP', '英镑', 1.0000, 2.0000, 9.0000, 8.7000, 9.3000, 'WARNING', 'ACTIVE'),
('JPY', '日元', 1.0000, 2.0000, 0.0500, 0.0480, 0.0520, 'WARNING', 'ACTIVE'),
('AUD', '澳元', 1.0000, 2.0000, 4.7000, 4.5000, 4.9000, 'WARNING', 'ACTIVE');

-- ============================================
-- 通知配置与记录
-- ============================================

-- 通知配置表
CREATE TABLE IF NOT EXISTS notification_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    config_name VARCHAR(100) COMMENT '配置名称',
    notify_type VARCHAR(50) COMMENT '通知类型：EXCHANGE_ALERT汇率预警，RISK_SCAN风险扫描',
    platform VARCHAR(50) COMMENT '推送平台：WECHAT企业微信，EMAIL邮件，DINGTALK钉钉',
    
    wechat_webhook_url VARCHAR(500) COMMENT '企业微信Webhook地址',
    wechat_secret_key VARCHAR(200) COMMENT '企业微信签名密钥',
    wechat_mentioned_list VARCHAR(500) COMMENT '@用户列表（userid）',
    wechat_mentioned_mobile_list VARCHAR(500) COMMENT '@用户列表（手机号）',
    
    smtp_host VARCHAR(100) COMMENT 'SMTP服务器地址',
    smtp_port INT COMMENT 'SMTP端口',
    smtp_username VARCHAR(100) COMMENT 'SMTP用户名',
    smtp_password VARCHAR(200) COMMENT 'SMTP密码',
    smtp_from VARCHAR(100) COMMENT '发件人邮箱',
    smtp_from_name VARCHAR(100) COMMENT '发件人名称',
    smtp_ssl_enabled TINYINT DEFAULT 0 COMMENT '是否启用SSL',
    smtp_start_tls_enabled TINYINT DEFAULT 1 COMMENT '是否启用STARTTLS',
    smtp_to VARCHAR(500) COMMENT '收件人邮箱',
    smtp_cc VARCHAR(500) COMMENT '抄送人邮箱',
    smtp_bcc VARCHAR(500) COMMENT '密送人邮箱',
    
    dingtalk_webhook_url VARCHAR(500) COMMENT '钉钉Webhook地址',
    dingtalk_secret_key VARCHAR(200) COMMENT '钉钉签名密钥',
    dingtalk_at_mobiles VARCHAR(500) COMMENT '@手机号列表',
    dingtalk_at_user_ids VARCHAR(500) COMMENT '@用户ID列表',
    dingtalk_at_all TINYINT DEFAULT 0 COMMENT '是否@所有人',
    
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认配置',
    remark VARCHAR(500) COMMENT '备注',
    
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    
    KEY idx_notify_type (notify_type),
    KEY idx_platform (platform)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知配置表';

-- 通知记录表
CREATE TABLE IF NOT EXISTS notification_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    notify_no VARCHAR(50) COMMENT '通知编号',
    
    notify_type VARCHAR(50) COMMENT '通知类型',
    platform VARCHAR(50) COMMENT '推送平台',
    
    business_type VARCHAR(50) COMMENT '业务类型',
    business_id BIGINT COMMENT '业务ID',
    business_no VARCHAR(50) COMMENT '业务编号',
    
    title VARCHAR(200) COMMENT '标题',
    content TEXT COMMENT '内容',
    
    receivers VARCHAR(500) COMMENT '接收人',
    cc_receivers VARCHAR(500) COMMENT '抄送接收人',
    
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    
    status VARCHAR(20) COMMENT '状态：PENDING待发送，SUCCESS发送成功，FAILED发送失败',
    error_message TEXT COMMENT '错误信息',
    retry_count INT DEFAULT 0 COMMENT '重试次数',
    
    sent_time DATETIME COMMENT '发送时间',
    next_retry_time DATETIME COMMENT '下次重试时间',
    
    remark VARCHAR(500) COMMENT '备注',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    KEY idx_notify_type (notify_type),
    KEY idx_platform (platform),
    KEY idx_status (status),
    KEY idx_business_id (business_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知记录表';

-- ============================================
-- 风险评估
-- ============================================

-- 风险评估表
CREATE TABLE IF NOT EXISTS risk_assessment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    assessment_no VARCHAR(50) COMMENT '评估编号',
    
    assessment_type VARCHAR(50) COMMENT '评估类型：MANUAL手动，AUTO自动',
    
    contract_id BIGINT COMMENT '合同ID',
    contract_no VARCHAR(50) COMMENT '合同编号',
    contract_name VARCHAR(200) COMMENT '合同名称',
    
    currency VARCHAR(10) COMMENT '货币',
    currency_name VARCHAR(50) COMMENT '货币名称',
    
    contract_amount DECIMAL(18,2) COMMENT '合同金额',
    contract_amount_cny DECIMAL(18,2) COMMENT '合同金额(人民币)',
    
    received_amount DECIMAL(18,2) COMMENT '已收款金额',
    received_amount_cny DECIMAL(18,2) COMMENT '已收款金额(人民币)',
    
    remaining_amount DECIMAL(18,2) COMMENT '剩余金额',
    remaining_amount_cny DECIMAL(18,2) COMMENT '剩余金额(人民币)',
    
    current_rate DECIMAL(18,6) COMMENT '当前汇率',
    contract_rate DECIMAL(18,6) COMMENT '合同汇率',
    
    rate_difference DECIMAL(18,6) COMMENT '汇率差',
    
    lock_id BIGINT COMMENT '锁汇申请ID',
    lock_no VARCHAR(50) COMMENT '锁汇编号',
    lock_amount DECIMAL(18,2) COMMENT '锁汇金额',
    lock_rate DECIMAL(18,6) COMMENT '锁汇汇率',
    lock_cost DECIMAL(18,2) COMMENT '锁汇成本',
    
    unrealized_profit_loss DECIMAL(18,2) COMMENT '未实现损益',
    profit_loss_type VARCHAR(20) COMMENT '损益类型：PROFIT盈利，LOSS亏损',
    
    risk_score DECIMAL(10,2) COMMENT '风险评分(0-100)',
    risk_level VARCHAR(20) COMMENT '风险等级：LOW低，MEDIUM中，HIGH高',
    
    assessment_status VARCHAR(20) COMMENT '评估状态',
    assessment_result VARCHAR(50) COMMENT '评估结果',
    suggest_action VARCHAR(1000) COMMENT '建议措施',
    
    handler VARCHAR(50) COMMENT '处理人',
    handler_id BIGINT COMMENT '处理人ID',
    handle_time DATETIME COMMENT '处理时间',
    
    remark VARCHAR(500) COMMENT '备注',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    KEY idx_contract_id (contract_id),
    KEY idx_risk_level (risk_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风险评估表';

-- ============================================
-- 初始化通知配置示例
-- ============================================

-- 汇率预警 - 企业微信配置
INSERT INTO notification_config (config_name, notify_type, platform, is_default, status) VALUES
('汇率预警-企业微信', 'EXCHANGE_ALERT', 'WECHAT', 1, 'ACTIVE');

-- 汇率预警 - 邮件配置
INSERT INTO notification_config (config_name, notify_type, platform, is_default, status) VALUES
('汇率预警-邮件', 'EXCHANGE_ALERT', 'EMAIL', 1, 'ACTIVE');

-- 风险扫描 - 企业微信配置
INSERT INTO notification_config (config_name, notify_type, platform, is_default, status) VALUES
('风险扫描-企业微信', 'RISK_SCAN', 'WECHAT', 1, 'ACTIVE');

-- 风险扫描 - 邮件配置
INSERT INTO notification_config (config_name, notify_type, platform, is_default, status) VALUES
('风险扫描-邮件', 'RISK_SCAN', 'EMAIL', 1, 'ACTIVE');

-- ============================================
-- 补充更多敏感词
-- ============================================

INSERT INTO regulation_sensitive_word (country_id, word_type, sensitive_word, sensitive_word_en, match_scope, risk_level, risk_description, suggest_action, suggest_replacement, status) VALUES
(1, 'POLITICAL', '西藏', 'Tibet', 'ALL', 'HIGH', '敏感政治用语，涉及主权问题', '请使用"中国西藏自治区"表述', '中国西藏自治区', 'ACTIVE'),
(1, 'POLITICAL', '新疆', 'Xinjiang', 'ALL', 'HIGH', '敏感政治用语，涉及主权问题', '请使用"中国新疆维吾尔自治区"表述', '中国新疆维吾尔自治区', 'ACTIVE'),
(1, 'POLITICAL', '南海', 'South China Sea', 'ALL', 'MEDIUM', '敏感区域名称', '请谨慎使用，避免政治表述', null, 'ACTIVE'),
(1, 'DOCUMENT', '原产地证', 'Certificate of Origin', 'INVOICE', 'LOW', '建议确认原产地证是否齐全', '请确认是否已准备好原产地证', null, 'ACTIVE'),
(2, 'LABELING', 'CE认证', 'CE Marking', 'INVOICE', 'MEDIUM', '欧盟市场强制认证要求', '请确认产品是否有有效CE认证', null, 'ACTIVE'),
(2, 'LABELING', 'RoHS', 'RoHS', 'INVOICE', 'MEDIUM', '欧盟有害物质限制要求', '请确认产品符合RoHS标准', null, 'ACTIVE'),
(2, 'LABELING', 'REACH', 'REACH', 'INVOICE', 'MEDIUM', '欧盟化学品注册要求', '请确认产品符合REACH法规', null, 'ACTIVE'),
(5, 'QUARANTINE', '木制品', 'Wooden Products', 'PACKING_LIST', 'HIGH', '澳大利亚对木制品检疫要求严格', '请提供熏蒸证明或使用非木质包装', null, 'ACTIVE'),
(5, 'QUARANTINE', '木质包装', 'Wooden Packaging', 'PACKING_LIST', 'HIGH', '澳大利亚要求木质包装必须熏蒸', '请提供IPPC熏蒸证明', null, 'ACTIVE'),
(1, 'PRODUCT', '食品', 'Food', 'INVOICE', 'MEDIUM', '食品类商品需要FDA认证', '请确认是否有FDA认证文件', null, 'ACTIVE'),
(1, 'PRODUCT', '药品', 'Medicine', 'INVOICE', 'HIGH', '药品出口需要特殊许可', '请确认是否有相关出口许可', null, 'ACTIVE'),
(1, 'PRODUCT', '医疗器械', 'Medical Device', 'INVOICE', 'HIGH', '医疗器械需要FDA认证', '请确认是否有FDA 510(k)或PMA', null, 'ACTIVE'),
(7, 'CERTIFICATION', 'KC认证', 'KC Certification', 'INVOICE', 'MEDIUM', '韩国市场强制认证要求', '请确认产品是否有有效KC认证', null, 'ACTIVE'),
(7, 'CERTIFICATION', 'KCs', 'KCs', 'INVOICE', 'MEDIUM', '韩国安全认证标志', '请确认产品是否符合KCs要求', null, 'ACTIVE');
