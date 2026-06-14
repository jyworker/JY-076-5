---
name: api-gateway-resilience-design
description: Design and implement a complete API gateway with resilience patterns (timeout, retry, circuit breaker, rate limiting, fallback, error standardization) for existing HTTP client libraries, including differential policy configuration and dynamic config center
source: auto-skill
extracted_at: '2026-06-14T11:19:34.676Z'
---

# API 网关弹性能力设计模式

为现有的 HTTP 客户端库添加完整的 API 网关弹性能力，包括超时控制、重试机制、熔断保护、流量控制、降级兜底和错误标准化。

## 适用场景

- 现有 SDK/库直接通过 HttpClient 调用接口，缺乏弹性能力
- 需要统一封装多种弹性策略
- 不同 API 接口需要差异化策略配置（如支付接口 vs 报表接口）
- 需要支持配置热更新和动态生效

## 核心架构分层

```
网关入口层 (gateway.core)     → ApiGateway 统一入口，策略编排执行
配置中心层 (gateway.config)   → 策略管理、热更新、变更通知
弹性组件层 (gateway.resilience) → 熔断器、限流器、降级缓存
异常模型层 (gateway.exception) → 错误码、标准化异常
结果模型层 (gateway.model)    → 统一响应结果封装
适配集成层 (gateway)          → 启动引导、HTTP 客户端适配
```

## 实现步骤

### 1. 设计弹性策略模型

为每种弹性能力创建独立的策略类：

- **TimeoutPolicy**: 连接超时 + 读取超时独立配置
- **RetryPolicy**: 指数退避算法，可配置最大重试次数、初始延迟、最大延迟、可重试的 HTTP 状态码和业务错误码
- **CircuitBreakerPolicy**: 经典三态（CLOSED → OPEN → HALF_OPEN），滑动窗口失败率统计 + 失败次数阈值双条件
- **RateLimitPolicy**: 支持令牌桶、漏桶、固定窗口、滑动窗口等算法
- **FallbackPolicy**: 四种策略（无降级 / 返回默认值 / 返回缓存 / 备用端点）
- **GatewayPolicy**: 聚合所有策略的总配置类，支持深拷贝隔离

### 2. 实现配置中心模型

```java
public interface ConfigCenter {
    GatewayPolicy getPolicy(String apiName);
    List<GatewayPolicy> getAllPolicies();
    void updatePolicy(GatewayPolicy policy);
    void addPolicy(GatewayPolicy policy);
    void removePolicy(String apiName);
    void addConfigChangeListener(ConfigChangeListener listener);
    void reload();
}
```

关键设计要点：
- 使用版本号机制跟踪配置变更
- 监听器模式支持配置变更通知
- 深拷贝隔离防止外部修改影响运行时
- 默认实现 MemoryConfigCenter，可扩展为 Nacos/Apollo 等

### 3. 实现熔断器组件

熔断器核心逻辑：
- **CLOSED 状态**: 正常执行，统计失败次数和失败率
- **OPEN 状态**: 拒绝请求，等待恢复时间
- **HALF_OPEN 状态**: 半开放探测，允许有限请求测试恢复

触发 OPEN 的条件（OR 关系）：
- 失败次数 >= failureThreshold
- 失败率 >= failureThresholdPercentage（需满足 minimumNumberOfCalls）

### 4. 实现限流器组件

支持多种算法的统一接口：
- **令牌桶**: 适合突发流量，支持 burstCapacity
- **固定窗口**: 简单高效，适合均匀流量
- **滑动窗口**: 更精确的统计，实现上可复用令牌桶逻辑

### 5. 创建核心网关入口

ApiGateway 执行流程：
1. 获取 API 对应的策略配置
2. 检查限流
3. 检查熔断器状态
4. 执行重试逻辑
5. 成功时更新熔断器状态
6. 失败时触发降级策略

### 6. 差异化策略配置

为不同类型的 API 创建不同的策略：

| 维度 | 支付类接口 | 报表类接口 | 设计考量 |
|------|-----------|-----------|----------|
| 读取超时 | 15s | 60s | 报表查询耗时更久 |
| 最大重试 | 2 次 | 5 次 | 支付幂等敏感，报表重试容忍度高 |
| 熔断阈值 | 10 次失败 / 60% | 20 次失败 / 40% | 支付更敏感，早熔断早保护 |
| 限流 QPS | 50/s | 20/s | 支付量大，报表量小 |
| 降级策略 | 不开启 | 缓存降级 | 支付必须实时，报表可接受旧数据 |

### 7. 集成到现有代码

创建适配器类（如 GatewayHttpClient）：
- 保持原有 API 签名的向后兼容性
- 提供 `*Direct` 后缀的方法用于直接调用回退
- 在构造时初始化网关和注册默认策略

## 注意事项

1. **避免破坏性修改**: 不要修改已有类的访问级别（如将 package-private 改为 public），应通过适配器模式实现集成
2. **测试覆盖**: 熔断器测试需准确理解失败率阈值和失败次数阈值的 OR 关系
3. **并发安全**: 配置中心的锁机制需统一，避免 policyMap 和 listeners 使用不同的同步策略
4. **端到端验证**: 除单元测试外，需验证网关的实际 HTTP 调用行为、超时控制、重试逻辑等

## 文件结构示例

```
src/main/java/com/iyzipay/gateway/
├── config/
│   ├── ConfigCenter.java
│   ├── ConfigChangeListener.java
│   ├── GatewayPolicy.java
│   ├── TimeoutPolicy.java
│   ├── RetryPolicy.java
│   ├── CircuitBreakerPolicy.java
│   ├── RateLimitPolicy.java
│   ├── FallbackPolicy.java
│   ├── MemoryConfigCenter.java
│   └── PolicyFactory.java
├── resilience/
│   ├── CircuitBreaker.java
│   ├── CircuitBreakerRegistry.java
│   ├── RateLimiter.java
│   ├── RateLimiterRegistry.java
│   └── FallbackCache.java
├── core/
│   ├── ApiGateway.java
│   └── GatewayContext.java
├── exception/
│   ├── GatewayErrorCode.java
│   └── GatewayException.java
├── model/
│   └── GatewayResult.java
├── GatewayHttpClient.java
└── GatewayBootstrap.java
```
