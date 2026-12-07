# Domain Event Consumer 使用指南

## 使用场景

- 领域事件响应
- 异步任务处理
- 系统解耦
- 流量削峰

## 使用方式

### @DomainEventConsumer

```java
@Slf4j
@Component
@RequiredArgsConstructor
@DomainEventConsumer(domain = "Order")
public class OrderCreatedEventConsumer {
    private final NotificationAppService notificationAppService;

    @EventHandler
    @MultiTransactional
    public void handle(OrderCreatedEvt event) {
        log.info("收到订单创建事件：orderId={}", event.getOrderId());
        notificationAppService.sendOrderCreatedNotification(event.getOrderId());
    }
}
```

### @RocketMQMessageListener

```java
@Slf4j
@Component
@RocketMQMessageListener(
    topic = "ORDER_CREATED_TOPIC",
    consumerGroup = "order_notification_consumer",
    messageModel = MessageModel.CLUSTERING,
    consumeMode = ConsumeMode.ORDERLY
)
public class OrderCreatedMqConsumer implements RocketMQListener<OrderCreatedEvt> {
    @Override
    @MultiTransactional
    public void onMessage(OrderCreatedEvt event) {
        log.info("收到订单创建消息：orderId={}", event.getOrderId());
        // 处理消息
    }
}
```

## 消费模式

| 模式 | consumeMode | 说明 |
|------|-------------|------|
| 有序消费 | `ORDERLY` | 按顺序处理（如：创建→支付→发货） |
| 并发消费 | `CONCURRENTLY` | 高性能，但不保证顺序 |

## 幂等性保证

```java
@EventHandler
@MultiTransactional
public void handle(OrderPaidEvt event) {
    // 检查是否已处理
    if (eventRepository.existsByEventId(event.getEventId())) {
        return;
    }
    // 处理业务
    // ...
    // 记录事件已处理
    eventRepository.save(event);
}
```

## 关键要点

1. **幂等性**：必须支持幂等处理
2. **异常抛出**：触发消息重试机制
3. **事务管理**：跨聚合标注 `@MultiTransactional`
4. **消费模式**：根据业务选择有序/并发
5. **日志记录**：记录消息处理开始、结束、异常