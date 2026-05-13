# 商用支付系统 Pay System

## 项目概述

基于 Java 21 + Spring Boot 3.2 + Spring Cloud 2023 构建的商用级支付产品，支持高并发、高可用、可扩展的支付解决方案。

## 核心特性

- **高并发**：支持 TPS > 10,000，P99 延迟 < 200ms
- **高可用**：SLA 99.99%，同城双活/异地多活架构
- **多渠道**：微信支付、支付宝、银联云闪付
- **安全性**：全链路加密、风控拦截、合规认证（PCI DSS）
- **可观测**：Prometheus + Grafana + ELK 全链路监控

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 21 | 编程语言 |
| Spring Boot | 3.2.0 | 基础框架 |
| Spring Cloud | 2023.0.0 | 微服务框架 |
| MyBatis Plus | 3.5.5 | ORM框架 |
| MySQL | 8.0 | 关系数据库 |
| Redis | 7.x | 缓存/分布式锁 |
| RocketMQ | 5.x | 消息队列 |
| Kubernetes | 1.28+ | 容器编排 |
| Docker | 24+ | 容器化 |

## 系统架构

```
CDN → GSLB → WAF → Nginx → Gateway → Microservices → MySQL/Redis/RocketMQ
```

### 服务模块（9个）

| 模块 | 端口 | 说明 |
|------|------|------|
| pay-gateway | 8080 | API网关，路由/鉴权/限流 |
| pay-merchant | 8081 | 商户服务，入驻/管理/密钥 |
| pay-order | 8082 | 订单服务，创建/查询/状态 |
| pay-payment | 8083 | 支付核心，支付/回调/通知 |
| pay-recon | 8084 | 对账服务，T+1对账/差异 |
| pay-settlement | 8085 | 结算服务，清算/打款 |
| pay-risk | 8086 | 风控服务，反欺诈/限流 |
| pay-channel | - | 渠道抽象（在payment中实现） |
| pay-common | - | 公共模块，工具/常量/异常 |

## 快速开始

### 本地开发

```bash
# 1. 克隆代码
git clone https://github.com/your-org/pay-system.git
cd pay-system

# 2. 编译打包
mvn clean package -DskipTests

# 3. 启动基础设施
docker-compose up -d mysql redis

# 4. 初始化数据库
mysql -h localhost -u root -p < docs/schema.sql
mysql -h localhost -u root -p < docs/schema_extension.sql

# 5. 启动服务
# 分别启动各模块的 Application.main()
```

### Docker部署

```bash
# 构建镜像并启动全部服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f pay-payment
```

### Kubernetes部署

```bash
# 创建命名空间
kubectl create namespace pay-system

# 部署配置
kubectl apply -f k8s/config/

# 部署服务
kubectl apply -f k8s/deployment/

# 部署Service和Ingress
kubectl apply -f k8s/service/
kubectl apply -f k8s/ingress/

# 查看状态
kubectl get pods -n pay-system
```

## API接口

### 商户接口
```
POST /api/merchant/register    # 商户注册
GET  /api/merchant/{merchantNo} # 商户查询
POST /api/merchant/validate    # API密钥校验
```

### 订单接口
```
POST /api/order/create         # 创建订单
GET  /api/order/{orderNo}      # 查询订单
```

### 支付接口
```
POST /api/payment/create       # 创建支付
POST /api/payment/pay/{paymentNo}  # 执行支付
GET  /api/payment/query/{paymentNo} # 查询支付
```

### 回调接口
```
POST /api/callback/wechat      # 微信回调
POST /api/callback/alipay      # 支付宝回调
```

## 支付流程

```
1. 商户注册 → 获取API密钥
2. 创建订单 → 获取orderNo
3. 创建支付 → 获取paymentNo（支持微信/支付宝）
4. 用户支付 → 调起渠道支付页面
5. 渠道回调 → 异步通知支付结果
6. 通知商户 → 回调商户通知地址（指数退避重试）
7. T+1对账 → 自动对账差异处理
8. T+1结算 → 自动结算资金
```

## 数据库设计

### 核心表
- `merchant` - 商户表
- `biz_order` - 业务订单表
- `payment_order` - 支付订单表
- `reconciliation_record` - 对账记录表
- `reconciliation_diff` - 差异明细表
- `settlement_record` - 结算记录表
- `risk_rule` - 风控规则表

详见 [docs/schema.sql](docs/schema.sql) 和 [docs/schema_extension.sql](docs/schema_extension.sql)

## 安全设计

### 传输安全
- 全站HTTPS（TLS 1.2+）
- 请求签名（HMAC-SHA256）
- 时间戳防重放（5分钟有效期）

### 数据安全
- 敏感数据AES-256加密存储
- 银行卡/身份证/手机号脱敏
- 数据库连接SSL加密

### 风控策略
- 单笔限额：50,000元
- 频率限制：每分钟10笔
- IP黑名单机制
- 异常交易拦截

## 监控告警

### 监控指标
- **业务指标**：成功率、QPS、响应时间
- **系统指标**：CPU、内存、磁盘、网络
- **数据库指标**：QPS、连接池、慢查询
- **中间件指标**：Redis命中率、MQ堆积量

### 告警规则
- P0（立即处理）：数据库宕机、支付核心错误率>1%
- P1（15分钟）：响应时间P99>500ms、服务实例宕机
- P2（1小时）：磁盘使用率>80%、内存使用率>85%

## 性能指标

| 指标 | 目标 | 测试方法 |
|------|------|----------|
| TPS | > 10,000 | JMeter压测 |
| P50 RT | < 100ms | JMeter压测 |
| P99 RT | < 200ms | JMeter压测 |
| 错误率 | < 0.1% | JMeter压测 |
| 并发用户 | 50,000 | JMeter压测 |

详见 [docs/performance_test_plan.md](docs/performance_test_plan.md)

## 文档目录

```
docs/
├── schema.sql                    # 数据库初始化脚本
├── schema_extension.sql          # 扩展表脚本
├── performance_test_plan.md      # 性能压测方案
├── security_audit_checklist.md   # 安全审计清单
└── ops_manual.md                 # 运维部署手册
```

## 开发规范

### 分支管理
- `main`：生产分支
- `develop`：开发分支
- `feature/*`：功能分支
- `hotfix/*`：紧急修复分支

### 代码规范
- 遵循阿里巴巴Java开发手册
- 单元测试覆盖率 > 80%
- SonarQube质量门禁通过
- 代码审查（Code Review）

## 版本历史

### v1.0.0 (2024-XX-XX)
- ✅ MVP核心支付功能
- ✅ 微信/支付宝渠道接入
- ✅ 商户/订单/支付三大核心域
- ✅ 对账/结算/风控扩展域
- ✅ Docker/K8s部署支持
- ✅ 监控告警体系

## 贡献指南

1. Fork 本仓库
2. 创建 Feature 分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

## 许可证

[MIT License](LICENSE)

## 联系方式

- 技术负责人：xxx@example.com
- 运维值班：138-xxxx-xxxx
- 安全事件：security@example.com

---

**注意**：本项目为商用支付系统，部署前请完成安全审计和合规认证。
