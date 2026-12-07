# 分布式锁使用指南

## 使用场景

- 防止重复提交
- 定时任务防并发
- 库存扣减防超卖
- 状态变更防并发

---

## 使用方式

### 方式 1：SimpleRedisLock

```java
@CommandHandler(desc = "创建订单")
public Order createOrder(CreateOrderCmd cmd) {
    LockScene lockScene = new LockScene("ORDER_CREATE");
    SimpleRedisLock lock = new SimpleRedisLock(lockScene, cmd.getOrderCode());
    return lock.execute(() -> {
        Order order = converter.toOrder(cmd);
        order.create(supplierClient, cmd.getLogisticsBrand());
        repository.save(order, cmd);
        return order;
    });
}
```

---

### 方式 2：@DistributedLock 注解

```java
@CommandHandler(desc = "创建订单")
@DistributedLock(key = "#cmd.orderCode", scene = "ORDER_CREATE")
public Order createOrder(CreateOrderCmd cmd) {
    Order order = converter.toOrder(cmd);
    order.create(supplierClient, cmd.getLogisticsBrand());
    repository.save(order, cmd);
    return order;
}
```

---

## LockScene 定义

```java
public enum LockScene {
    ORDER_CREATE("订单创建"),
    ORDER_PAYMENT("订单支付"),
    INVENTORY_REDUCE("库存扣减"),
    COUPON_RECEIVE("优惠券领取");
    
    private final String desc;
}
```

---

## 常见错误

| 错误 | 正确做法 |
|------|----------|
| 锁粒度太粗（锁整个方法） | 锁特定资源（`key = "#cmd.orderCode"`） |
| 锁粒度太细（不加锁） | 锁关键资源（组合键如 `customerId + ':' + orderCode`） |
| 手动加锁未释放（try-finally遗漏） | 使用 `execute()` 方法自动释放 |

---

## 关键要点

1. **锁场景定义清晰**：使用 `LockScene` 枚举
2. **锁粒度适中**：不粗不细，锁关键资源
3. **自动释放**：使用 `execute()` 方法
4. **锁键设计**：业务主键或组合键