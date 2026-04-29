-- ============================================
-- 数据库升级脚本 - 财务管理功能增强
-- 执行此脚本以添加分次核销、成本汇总等功能
-- ============================================

-- 1. 新增分次核销明细表
CREATE TABLE IF NOT EXISTS finance_payment_verify_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    payment_id BIGINT NOT NULL COMMENT '收付款记录ID',
    payment_no VARCHAR(50) COMMENT '收付款编号',
    verify_no VARCHAR(50) COMMENT '核销编号',
    currency VARCHAR(10) COMMENT '货币',
    verify_amount DECIMAL(18,2) COMMENT '核销金额',
    verify_amount_cny DECIMAL(18,2) COMMENT '核销人民币金额',
    exchange_rate DECIMAL(10,4) COMMENT '汇率',
    verify_time DATETIME COMMENT '核销时间',
    verify_by BIGINT COMMENT '核销人ID',
    verify_by_name VARCHAR(50) COMMENT '核销人姓名',
    verify_remark VARCHAR(500) COMMENT '核销备注',
    status VARCHAR(20) DEFAULT 'VERIFIED' COMMENT '状态',
    create_by BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_payment_id (payment_id),
    KEY idx_payment_no (payment_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分次核销明细表';

-- 2. 为收付款表添加分次核销相关字段
ALTER TABLE finance_payment ADD COLUMN unverified_amount DECIMAL(18,2) COMMENT '未核销金额';
ALTER TABLE finance_payment ADD COLUMN unverified_amount_cny DECIMAL(18,2) COMMENT '未核销人民币金额';
ALTER TABLE finance_payment ADD COLUMN verified_amount DECIMAL(18,2) COMMENT '已核销金额';
ALTER TABLE finance_payment ADD COLUMN verified_amount_cny DECIMAL(18,2) COMMENT '已核销人民币金额';
ALTER TABLE finance_payment ADD COLUMN verify_count INT DEFAULT 0 COMMENT '核销次数';
ALTER TABLE finance_payment ADD COLUMN invoiced_amount DECIMAL(18,2) COMMENT '已开票金额';
ALTER TABLE finance_payment ADD COLUMN invoiced_amount_cny DECIMAL(18,2) COMMENT '已开票人民币金额';
ALTER TABLE finance_payment ADD COLUMN invoice_status VARCHAR(20) DEFAULT 'PENDING' COMMENT '开票状态：PENDING待开票，PARTIAL部分开票，COMPLETED已完成';

-- 3. 为合同表添加开票和退税相关字段
ALTER TABLE import_export_contract ADD COLUMN cost_amount DECIMAL(18,2) COMMENT '成本金额';
ALTER TABLE import_export_contract ADD COLUMN cost_amount_cny DECIMAL(18,2) COMMENT '成本人民币金额';
ALTER TABLE import_export_contract ADD COLUMN invoice_status VARCHAR(20) DEFAULT 'PENDING' COMMENT '开票状态：PENDING待开票，PARTIAL部分开票，COMPLETED已完成';
ALTER TABLE import_export_contract ADD COLUMN invoiced_amount DECIMAL(18,2) COMMENT '已开票金额';
ALTER TABLE import_export_contract ADD COLUMN invoiced_amount_cny DECIMAL(18,2) COMMENT '已开票人民币金额';
ALTER TABLE import_export_contract ADD COLUMN tax_refund_status VARCHAR(20) DEFAULT 'PENDING' COMMENT '退税状态：PENDING待申请，IN_PROGRESS申请中，COMPLETED已完成';
ALTER TABLE import_export_contract ADD COLUMN tax_refund_amount DECIMAL(18,2) COMMENT '退税金额';

-- 4. 为物流单表添加费用相关字段
ALTER TABLE logistics_shipment ADD COLUMN freight DECIMAL(18,2) COMMENT '运费';
ALTER TABLE logistics_shipment ADD COLUMN freight_cny DECIMAL(18,2) COMMENT '运费人民币';
ALTER TABLE logistics_shipment ADD COLUMN insurance DECIMAL(18,2) COMMENT '保险费';
ALTER TABLE logistics_shipment ADD COLUMN insurance_cny DECIMAL(18,2) COMMENT '保险费人民币';
ALTER TABLE logistics_shipment ADD COLUMN other_fees DECIMAL(18,2) COMMENT '其他费用';
ALTER TABLE logistics_shipment ADD COLUMN other_fees_cny DECIMAL(18,2) COMMENT '其他费用人民币';
ALTER TABLE logistics_shipment ADD COLUMN total_fees DECIMAL(18,2) COMMENT '总费用';
ALTER TABLE logistics_shipment ADD COLUMN total_fees_cny DECIMAL(18,2) COMMENT '总费用人民币';
ALTER TABLE logistics_shipment ADD COLUMN cost_currency VARCHAR(10) COMMENT '费用货币';
ALTER TABLE logistics_shipment ADD COLUMN cost_exchange_rate DECIMAL(10,4) COMMENT '费用汇率';

-- 5. 更新现有收付款记录的默认值
UPDATE finance_payment 
SET unverified_amount = amount,
    unverified_amount_cny = amount_cny,
    verified_amount = 0,
    verified_amount_cny = 0,
    verify_count = 0,
    invoiced_amount = 0,
    invoiced_amount_cny = 0,
    invoice_status = 'PENDING'
WHERE unverified_amount IS NULL;
