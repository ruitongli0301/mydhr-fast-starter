---
id: CAP-INFRA-MQ-KAFKA
name: 动态多实例 MQ 与 Kafka 中间件底座
category: backend / infra
update: 2026-08-28
tags: [MQ, RabbitMQ, Kafka, 消息队列, 异步解耦, DynamicMqProvider, DynamicKafkaProvider, 多实例]
---

# 能力名称: 动态多实例 MQ 与 Kafka 中间件底座 (Dynamic Messaging Engine)

## 1. 核心定位与适用场景
- **解决什么问题**：零 `application.yml` 硬编码、由数据库纵表/租户动态驱动的 RabbitMQ 与 Kafka 生产者发送、动态消费者监听与优雅降级。
- **何时使用**：
  - 异步大批量数据处理（如 Excel 批量导入后异步解析）。
  - 跨模块事件通知（如员工入职事件触发下游多系统初始化）。
  - 大模型审计日志、出海爬虫任务流分发。

## 2. 核心调用契约 (Contract)

### A. RabbitMQ 动态工厂
- **工厂类**：`org.mydhr.system.factory.DynamicMqProvider`
- **生产者发送**：
  ```java
  // 获取 RabbitTemplate 并发送 (自动按租户/实例路由)
  RabbitTemplate rabbitTemplate = dynamicMqProvider.getRabbitTemplate(instanceKey);
  rabbitTemplate.convertAndSend(exchange, routingKey, message);
  ```

### B. Kafka 动态工厂
- **工厂类**：`org.mydhr.system.factory.DynamicKafkaProvider`
- **生产者发送**：
  ```java
  // 获取 KafkaTemplate 并异步发送
  KafkaTemplate<String, String> kafkaTemplate = dynamicKafkaProvider.getKafkaTemplate(instanceKey);
  kafkaTemplate.send(topic, key, jsonPayload);
  ```

## 3. 反模式替代指引 (Anti-Patterns)
- ❌ **禁止**：在 `application.yml` 中硬编码 MQ/Kafka 的 host、port、password。
- ❌ **禁止**：消费者在消息处理失败时吞掉异常且未配置死信队列（DLQ）。
- ❌ **禁止**：在强一致性事务内同步等待消息确认。

## 4. 黄金最小代码示例 (Minimal Skeleton)

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogProducerImpl {

    private final DynamicKafkaProvider dynamicKafkaProvider;

    public void sendAuditLog(String tenantId, AuditLogBo logBo) {
        try {
            KafkaTemplate<String, String> template = dynamicKafkaProvider.getKafkaTemplate("kafka-audit-cluster");
            template.send("topic-audit-events", tenantId, JSON.toJSONString(logBo));
        } catch (Exception e) {
            log.error("Kafka 发送审计日志失败，触发本地 fallback 降级", e);
            // 优雅降级到本地日志或数据库
        }
    }
}
```
