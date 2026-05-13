-- 商户表
CREATE TABLE IF NOT EXISTS merchant (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    merchant_no VARCHAR(32) NOT NULL UNIQUE COMMENT '商户编号',
    merchant_name VARCHAR(100) NOT NULL COMMENT '商户名称',
    contact_name VARCHAR(50) COMMENT '联系人姓名',
    contact_phone VARCHAR(20) COMMENT '联系人电话',
    contact_email VARCHAR(100) COMMENT '联系人邮箱',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    balance DECIMAL(16,2) DEFAULT 0.00 COMMENT '账户余额',
    api_key VARCHAR(64) COMMENT 'API密钥',
    notify_url VARCHAR(255) COMMENT '默认通知地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_merchant_no (merchant_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户表';

-- 订单表
CREATE TABLE IF NOT EXISTS biz_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单编号',
    merchant_no VARCHAR(32) NOT NULL COMMENT '商户编号',
    user_id VARCHAR(64) COMMENT '用户ID',
    amount DECIMAL(16,2) NOT NULL COMMENT '订单金额',
    currency VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待支付 1-已支付 2-已取消 3-已退款',
    subject VARCHAR(200) COMMENT '订单标题',
    body VARCHAR(500) COMMENT '订单描述',
    expire_time DATETIME COMMENT '过期时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_order_no (order_no),
    INDEX idx_merchant_no (merchant_no),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务订单表';

-- 支付订单表
CREATE TABLE IF NOT EXISTS payment_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    payment_no VARCHAR(32) NOT NULL UNIQUE COMMENT '支付单号',
    order_no VARCHAR(32) NOT NULL COMMENT '业务订单号',
    merchant_no VARCHAR(32) NOT NULL COMMENT '商户编号',
    channel_code VARCHAR(20) NOT NULL COMMENT '渠道编码: wechat/alipay/unionpay',
    amount DECIMAL(16,2) NOT NULL COMMENT '支付金额',
    currency VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待支付 1-支付中 2-支付成功 3-支付失败 4-已关闭 5-已退款',
    subject VARCHAR(200) COMMENT '支付标题',
    body VARCHAR(500) COMMENT '支付描述',
    notify_url VARCHAR(255) COMMENT '通知地址',
    return_url VARCHAR(255) COMMENT '跳转地址',
    channel_trade_no VARCHAR(64) COMMENT '渠道交易号',
    user_id VARCHAR(64) COMMENT '用户ID',
    client_ip VARCHAR(50) COMMENT '客户端IP',
    expire_time DATETIME COMMENT '过期时间',
    pay_time DATETIME COMMENT '支付完成时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_payment_no (payment_no),
    INDEX idx_order_no (order_no),
    INDEX idx_merchant_no (merchant_no),
    INDEX idx_channel_trade_no (channel_trade_no),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付订单表';
