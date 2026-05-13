-- 对账记录表
CREATE TABLE IF NOT EXISTS reconciliation_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    recon_date VARCHAR(10) NOT NULL COMMENT '对账日期',
    channel_code VARCHAR(20) NOT NULL COMMENT '渠道编码',
    merchant_no VARCHAR(32) COMMENT '商户编号',
    total_count INT DEFAULT 0 COMMENT '总笔数',
    total_amount DECIMAL(16,2) DEFAULT 0.00 COMMENT '总金额',
    match_count INT DEFAULT 0 COMMENT '匹配笔数',
    match_amount DECIMAL(16,2) DEFAULT 0.00 COMMENT '匹配金额',
    diff_count INT DEFAULT 0 COMMENT '差异笔数',
    diff_amount DECIMAL(16,2) DEFAULT 0.00 COMMENT '差异金额',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待对账 1-对账中 2-对账完成',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_recon_date (recon_date),
    INDEX idx_channel_code (channel_code),
    INDEX idx_merchant_no (merchant_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账记录表';

-- 差异明细表
CREATE TABLE IF NOT EXISTS reconciliation_diff (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    recon_id BIGINT NOT NULL COMMENT '对账记录ID',
    payment_no VARCHAR(32) COMMENT '支付单号',
    channel_trade_no VARCHAR(64) COMMENT '渠道交易号',
    diff_type TINYINT COMMENT '差异类型: 1-单边账 2-金额不符 3-状态不符',
    local_amount DECIMAL(16,2) COMMENT '本地金额',
    channel_amount DECIMAL(16,2) COMMENT '渠道金额',
    local_status TINYINT COMMENT '本地状态',
    channel_status VARCHAR(20) COMMENT '渠道状态',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_recon_id (recon_id),
    INDEX idx_payment_no (payment_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账差异明细表';

-- 结算记录表
CREATE TABLE IF NOT EXISTS settlement_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    settlement_no VARCHAR(32) NOT NULL UNIQUE COMMENT '结算单号',
    merchant_no VARCHAR(32) NOT NULL COMMENT '商户编号',
    settlement_date VARCHAR(10) NOT NULL COMMENT '结算日期',
    total_amount DECIMAL(16,2) NOT NULL COMMENT '交易总金额',
    fee_amount DECIMAL(16,2) NOT NULL COMMENT '手续费',
    settlement_amount DECIMAL(16,2) NOT NULL COMMENT '结算金额',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待结算 1-结算中 2-结算完成',
    bank_account VARCHAR(50) COMMENT '银行账号',
    bank_name VARCHAR(100) COMMENT '银行名称',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_settlement_no (settlement_no),
    INDEX idx_merchant_no (merchant_no),
    INDEX idx_settlement_date (settlement_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='结算记录表';

-- 渠道配置表
CREATE TABLE IF NOT EXISTS channel_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    channel_code VARCHAR(20) NOT NULL UNIQUE COMMENT '渠道编码: wechat/alipay',
    channel_name VARCHAR(50) COMMENT '渠道名称',
    app_id VARCHAR(64) COMMENT '应用ID',
    mch_id VARCHAR(64) COMMENT '商户号',
    private_key TEXT COMMENT '私钥',
    public_key TEXT COMMENT '公钥',
    api_v3_key VARCHAR(64) COMMENT 'APIv3密钥',
    notify_url VARCHAR(255) COMMENT '通知地址',
    return_url VARCHAR(255) COMMENT '跳转地址',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_channel_code (channel_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='渠道配置表';

-- 风控规则表
CREATE TABLE IF NOT EXISTS risk_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    rule_code VARCHAR(50) NOT NULL UNIQUE COMMENT '规则编码',
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    rule_type TINYINT NOT NULL COMMENT '规则类型: 1-金额限制 2-频率限制 3-IP黑名单',
    rule_config VARCHAR(500) COMMENT '规则配置JSON',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    priority INT DEFAULT 100 COMMENT '优先级',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_rule_code (rule_code),
    INDEX idx_rule_type (rule_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风控规则表';
