# DomainService 实现指南

## 职责
承载单一聚合的写操作业务逻辑，不包含跨聚合操作。

## 基类
```java
BaseDomainService<Agg, Repo>
```

| 参数 | 说明 |
|------|------|
| `Agg` | 聚合根类型（如 `Order`） |
| `Repo` | Repository 接口（如 `OrderRepository`） |

## 标准模板

```java
@Slf4j
@Service
@RequiredArgsConstructor
@DomainService(domain = "Order")
public class OrderDomainService extends BaseDomainService<Order, OrderRepository> {
    private final OrderDomainConvertor convertor;

    @CommandHandler(desc = "创建订单")
    public Order createOrder(CreateOrderCmd cmd) {
        // 1. 参数校验（对 Cmd 校验）
        validate(cmd, v -> {
            v.notBlank(cmd.getOrderCode(), "订单编号不能为空");
            v.notNull(cmd.getAmount(), "订单金额不能为空");
        });
        
        // 2. 转换 Cmd → DomainObject
        Order order = convertor.toDomain(cmd);
        
        // 3. 持久化
        repository.save(order, cmd);
        
        // 4. 发布事件（按需发布）
        publish(new OrderCreatedEvt(order.getId(), order.getOrderCode()));
        
        return order;
    }

    @CommandHandler(desc = "支付订单")
    public Order payOrder(PayOrderCmd cmd) {
        // 1. 参数校验
        validate(cmd, v -> v.notBlank(cmd.getOrderId(), "订单ID不能为空"));
        
        // 2. 仓储查找
        Order order = repository.findById(cmd.getOrderId());
        
        // 3. 调用 DomainObject 的业务方法
        order.pay(cmd.getPayAmount());
        
        // 4. 持久化
        repository.update(order, cmd);
        
        // 5. 发布事件
        publish(new OrderPaidEvt(order.getId(), cmd.getPayAmount()));
        
        return order;
    }
}
```

## 核心方法

| 方法 | 说明 |
|------|------|
| `validate(obj, v -> {...})` | 领域校验 |
| `repository.save(agg, context)` | 持久化聚合根 |
| `publish(aggClass, aggId, event)` | 发布领域事件 |
| `findById(id)` | 按 ID 查询聚合根 |

## 常见错误

| 错误 | 正确做法 |
|------|----------|
| 跨聚合操作 | 跨聚合应在 AppService |
| 直接操作 Entity | 调用聚合根方法 |
| 忘记调用 validate() | 必须调用 validate() |
| 事务外发布事件 | 在方法内发布事件 |

## 上下游关系

| 上游 | 下游 |
|------|------|
| AppService / JobProcessor / Consumer | Repository / 聚合根 / DomainEvent |
