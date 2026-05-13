# 性能压测方案

## 1. 压测目标

| 指标 | 目标值 | 说明 |
|------|--------|------|
| TPS | > 10,000 | 支付接口每秒事务数 |
| 平均响应时间 | < 100ms | P50响应时间 |
| P99响应时间 | < 200ms | 99%请求响应时间 |
| 错误率 | < 0.1% | 失败请求占比 |
| 并发用户数 | 50,000 | 同时在线用户 |

## 2. 压测场景

### 场景1：支付下单
- API: POST /api/payment/create
- 并发: 10,000
- 持续时间: 10分钟
- 数据准备: 100个测试商户，10万个测试订单

### 场景2：支付查询
- API: GET /api/payment/query/{paymentNo}
- 并发: 20,000
- 持续时间: 10分钟
- 特点: 高并发读，Redis缓存命中

### 场景3：混合场景
- 比例: 下单40% + 查询50% + 回调10%
- 并发: 15,000
- 持续时间: 30分钟

## 3. 压测工具

### JMeter配置
```xml
<?xml version="1.0" encoding="UTF-8"?>
<jmeterTestPlan version="1.2" properties="5.0" jmeter="5.6.2">
  <hashTree>
    <TestPlan guiclass="TestPlanGui" testclass="TestPlan" testname="支付系统压测" enabled="true">
      <stringProp name="TestPlan.comments"></stringProp>
      <boolProp name="TestPlan.functional_mode">false</boolProp>
      <boolProp name="TestPlan.tearDown_on_shutdown">true</boolProp>
      <boolProp name="TestPlan.serialize_threadgroups">false</boolProp>
      <elementProp name="TestPlan.user_defined_variables" elementType="Arguments">
        <collectionProp name="Arguments.arguments">
          <elementProp name="base_url" elementType="Argument">
            <stringProp name="Argument.value">http://localhost:8080</stringProp>
            <stringProp name="Argument.name">base_url</stringProp>
          </elementProp>
        </collectionProp>
      </elementProp>
    </TestPlan>
  </hashTree>
</jmeterTestPlan>
```

## 4. 监控指标

### 应用层
- JVM内存使用率
- GC频率和耗时
- 线程池使用情况
- SQL执行时间和慢查询

### 系统层
- CPU使用率
- 内存使用率
- 磁盘I/O
- 网络带宽

### 数据库层
- QPS/TPS
- 连接池使用率
- 锁等待时间
- 主从延迟

## 5. 压测执行步骤

1. **环境准备**
   ```bash
   # 部署压测环境
   docker-compose -f docker-compose.perf.yml up -d
   
   # 初始化测试数据
   mysql -h perf-mysql -u root -p < docs/perf_test_data.sql
   ```

2. **基线测试**
   - 单用户验证功能正确性
   - 记录基线性能数据

3. **梯度加压**
   - 100用户 → 1000用户 → 5000用户 → 10000用户 → 50000用户
   - 每个梯度持续5分钟，观察系统表现

4. **稳定性测试**
   - 目标并发持续运行4小时
   - 观察内存泄漏、连接泄漏等问题

5. **破坏性测试**
   - 数据库主从切换
   - Redis集群节点宕机
   - 服务实例缩容

## 6. 优化策略

### 如果TPS不达标
1. 增加数据库连接池大小
2. 优化SQL，添加索引
3. 增加Redis缓存命中率
4. 扩容服务实例

### 如果响应时间过长
1. 优化热点代码
2. 异步化处理
3. 数据库读写分离
4. 增加本地缓存（Caffeine）

### 如果错误率高
1. 检查限流配置
2. 优化超时设置
3. 增加熔断降级
4. 检查数据库锁竞争

## 7. 压测报告模板

```
# 压测报告

## 测试环境
- 日期: 2024-XX-XX
- 版本: v1.0.0
- 环境: 生产等压环境

## 测试结果
| 指标 | 目标 | 实际 | 状态 |
|------|------|------|------|
| TPS | >10000 | XX | ✅/❌ |
| 平均RT | <100ms | XXms | ✅/❌ |
| P99 RT | <200ms | XXms | ✅/❌ |
| 错误率 | <0.1% | XX% | ✅/❌ |

## 瓶颈分析
1. XXXX
2. XXXX

## 优化建议
1. XXXX
2. XXXX

## 结论
[是否通过压测，是否可上线]
```
