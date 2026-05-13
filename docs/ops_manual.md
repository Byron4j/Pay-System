# 运维部署手册

## 1. 环境规划

### 生产环境架构
```
                    [CDN]
                     |
              [GSLB/DNS]
                     |
              [WAF/Firewall]
                     |
         [Nginx Load Balancer]
            /        |        \
     [Gateway]  [Gateway]  [Gateway]
          |          |          |
    [Service Mesh / Kubernetes]
          |          |          |
    [Microservices Cluster]
          |          |          |
    [MySQL Primary-Replica]
          |          |          |
    [Redis Cluster]
          |          |          |
    [RocketMQ Cluster]
```

### 服务器配置
| 服务 | 实例数 | CPU | 内存 | 存储 | 说明 |
|------|--------|-----|------|------|------|
| Gateway | 3 | 4核 | 8G | 50G | 流量入口 |
| Payment | 5 | 8核 | 16G | 100G | 支付核心 |
| Order | 3 | 4核 | 8G | 100G | 订单服务 |
| Merchant | 3 | 4核 | 8G | 100G | 商户服务 |
| MySQL | 2 | 16核 | 64G | 1T SSD | 主从架构 |
| Redis | 6 | 8核 | 32G | 200G | 3主3从 |
| RocketMQ | 3 | 8核 | 16G | 500G | 消息队列 |

## 2. 部署流程

### 2.1 前置准备
```bash
# 1. 创建命名空间
kubectl create namespace pay-system

# 2. 创建ConfigMap
kubectl create configmap pay-config \
  --from-file=application.yml \
  -n pay-system

# 3. 创建Secret
kubectl create secret generic pay-secret \
  --from-literal=db-password='xxxx' \
  --from-literal=redis-password='xxxx' \
  -n pay-system
```

### 2.2 数据库部署
```bash
# 1. 部署MySQL主从
kubectl apply -f k8s/mysql/master.yaml
kubectl apply -f k8s/mysql/slave.yaml
kubectl apply -f k8s/mysql/service.yaml

# 2. 初始化数据库
kubectl exec -it mysql-master-0 -n pay-system -- mysql -u root -p < docs/schema.sql
kubectl exec -it mysql-master-0 -n pay-system -- mysql -u root -p < docs/schema_extension.sql

# 3. 部署Redis集群
kubectl apply -f k8s/redis/redis-cluster.yaml

# 4. 部署RocketMQ
kubectl apply -f k8s/rocketmq/nameserver.yaml
kubectl apply -f k8s/rocketmq/broker.yaml
```

### 2.3 应用部署
```bash
# 1. 构建镜像
mvn clean package -DskipTests
docker build -t pay-payment:v1.0.0 ./pay-payment
docker build -t pay-order:v1.0.0 ./pay-order
docker build -t pay-merchant:v1.0.0 ./pay-merchant
docker build -t pay-gateway:v1.0.0 ./pay-gateway

# 2. 推送镜像到仓库
docker tag pay-payment:v1.0.0 registry.example.com/pay-system/pay-payment:v1.0.0
docker push registry.example.com/pay-system/pay-payment:v1.0.0

# 3. 部署到K8s
kubectl apply -f k8s/deployment/payment.yaml
kubectl apply -f k8s/deployment/order.yaml
kubectl apply -f k8s/deployment/merchant.yaml
kubectl apply -f k8s/deployment/gateway.yaml

# 4. 创建Service和Ingress
kubectl apply -f k8s/service/payment.yaml
kubectl apply -f k8s/ingress/gateway.yaml
```

## 3. 监控告警

### 3.1 Prometheus监控
```yaml
# prometheus.yml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'pay-services'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: 
        - 'pay-gateway:8080'
        - 'pay-payment:8083'
        - 'pay-order:8082'
        - 'pay-merchant:8081'
```

### 3.2 告警规则
```yaml
# alert-rules.yml
groups:
  - name: pay-alerts
    rules:
      - alert: HighErrorRate
        expr: rate(http_requests_total{status=~"5.."}[5m]) > 0.01
        for: 2m
        labels:
          severity: critical
        annotations:
          summary: "错误率过高"
          description: "服务 {{ $labels.service }} 错误率超过 1%"

      - alert: HighLatency
        expr: histogram_quantile(0.99, rate(http_request_duration_seconds_bucket[5m])) > 0.5
        for: 3m
        labels:
          severity: warning
        annotations:
          summary: "响应时间过长"
          description: "P99 响应时间超过 500ms"

      - alert: DatabaseDown
        expr: mysql_up == 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "数据库宕机"
          description: "MySQL 实例 {{ $labels.instance }} 无法访问"
```

### 3.3 Grafana仪表板
```json
{
  "dashboard": {
    "title": "支付系统监控大盘",
    "panels": [
      {
        "title": "QPS",
        "type": "graph",
        "targets": [
          {
            "expr": "rate(http_requests_total[5m])"
          }
        ]
      },
      {
        "title": "响应时间",
        "type": "graph",
        "targets": [
          {
            "expr": "histogram_quantile(0.99, rate(http_request_duration_seconds_bucket[5m]))"
          }
        ]
      }
    ]
  }
}
```

## 4. 日志管理

### 4.1 ELK配置
```yaml
# filebeat.yml
filebeat.inputs:
- type: log
  enabled: true
  paths:
    - /var/log/pay-system/*.log
  fields:
    service: pay-system
  fields_under_root: true

output.elasticsearch:
  hosts: ["elasticsearch:9200"]
  index: "pay-system-%{+yyyy.MM.dd}"
```

### 4.2 日志规范
```java
// 正确的日志记录方式
log.info("支付成功|paymentNo={}|orderNo={}|amount={}|channel={}|elapsed={}ms", 
    paymentNo, orderNo, amount, channel, elapsed);

// 错误日志
log.error("支付失败|paymentNo={}|error={}", paymentNo, e.getMessage(), e);
```

## 5. 备份恢复

### 5.1 数据库备份
```bash
# 每日全量备份
0 2 * * * mysqldump -h mysql-master -u backup -p pay_system > /backup/pay_system_$(date +%Y%m%d).sql

# 实时增量备份（binlog）
mysqlbinlog --read-from-remote-server --host=mysql-master --user=backup --password --raw mysql-bin.000001

# 备份保留策略
find /backup -name "pay_system_*.sql" -mtime +30 -delete
```

### 5.2 Redis备份
```bash
# 开启AOF持久化
appendonly yes
appendfsync everysec

# 定期BGSAVE
0 3 * * * redis-cli BGSAVE
```

### 5.3 灾难恢复
```bash
# RTO < 5分钟，RPO < 30秒

# 1. 主库故障，切换从库
kubectl exec -it mysql-slave-0 -- mysql -e "STOP SLAVE; RESET SLAVE ALL;"

# 2. 服务故障，自动重启
kubectl rollout restart deployment/pay-payment -n pay-system

# 3. 数据恢复
mysql -h mysql-master -u root -p pay_system < /backup/pay_system_20240101.sql
```

## 6. 扩容缩容

### 6.1 手动扩容
```bash
# HPA配置
kubectl autoscale deployment pay-payment \
  --cpu-percent=70 \
  --min=3 \
  --max=20 \
  -n pay-system

# 手动扩容
kubectl scale deployment pay-payment --replicas=10 -n pay-system
```

### 6.2 数据库扩容
```bash
# 读写分离扩容
# 1. 添加从库
kubectl apply -f k8s/mysql/slave-new.yaml

# 2. 更新ProxySQL配置
kubectl exec -it proxysql-0 -- mysql -u admin -p -h 127.0.0.1 -P 6032 \
  -e "INSERT INTO mysql_servers (hostgroup_id, hostname, port) VALUES (2, 'mysql-slave-new', 3306); LOAD MYSQL SERVERS TO RUNTIME;"
```

## 7. 常见问题处理

### 7.1 数据库连接池耗尽
```bash
# 现象：大量请求超时，报错"Too many connections"
# 处理：
1. 检查连接池配置，适当增大maxPoolSize
2. 检查是否有慢SQL导致连接不释放
3. 临时扩容数据库连接数：SET GLOBAL max_connections = 2000;
```

### 7.2 Redis内存告警
```bash
# 现象：Redis内存使用超过80%
# 处理：
1. 检查是否有大Key：redis-cli --bigkeys
2. 调整过期策略：maxmemory-policy allkeys-lru
3. 扩容Redis集群节点
```

### 7.3 消息队列堆积
```bash
# 现象：RocketMQ消息堆积超过100万
# 处理：
1. 检查消费者状态：kubectl logs rocketmq-consumer-xx
2. 临时扩容消费者实例
3. 检查是否有消费异常导致阻塞
```

## 8. 值班手册

### 8.1 巡检清单（每日）
- [ ] 检查系统整体健康状态
- [ ] 检查数据库主从延迟
- [ ] 检查Redis集群状态
- [ ] 检查消息队列堆积情况
- [ ] 检查磁盘空间使用率
- [ ] 检查昨日交易统计数据

### 8.2 应急联系人
| 角色 | 姓名 | 电话 | 职责 |
|------|------|------|------|
| 运维负责人 | XXX | 138xxxx | 系统故障处理 |
| 开发负责人 | XXX | 139xxxx | 代码问题修复 |
| DBA | XXX | 137xxxx | 数据库问题 |
| 安全负责人 | XXX | 136xxxx | 安全事件响应 |

### 8.3 升级流程
1. 发布前在测试环境验证
2. 灰度发布（1% → 10% → 50% → 100%）
3. 监控关键指标30分钟
4. 发现问题立即回滚
5. 记录发布日志
