# DomainObject（聚合根）实现指南

## 职责

**聚合根是业务逻辑的唯一载体**，所有业务行为（创建、验证、状态变更、业务规则）必须放在 DomainObject 的方法中。

## 基类

```java
BaseAggregateRoot
```

## 标准模板

```java
@Data
@DomainObject(type = AGGREGATE_ROOT)
public class Order extends BaseAggregateRoot<Long> {
    
    @DomainId private Long id;
    @DomainField private String orderCode;
    @DomainField private BigDecimal amount;
    @DomainField private OrderStatus status;

    /**
     * 工厂方法：创建订单（使用简单参数，不依赖 Cmd）
     */
    public static Order create(String orderCode, BigDecimal amount, String operator) {
        Order order = new Order();
        order.setOrderCode(orderCode);
        order.setAmount(amount);
        order.setStatus(OrderStatus.CREATED);
        order.validateCreation();
        return order;
    }
    
    /**
     * 业务方法：支付订单（使用简单参数）
     */
    public void pay(BigDecimal payAmount) {
        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException("订单状态不正确");
        }
        if (amount.compareTo(payAmount) != 0) {
            throw new IllegalArgumentException("支付金额不一致");
        }
        this.status = OrderStatus.PAID;
        this.payTime = LocalDateTime.now();
        this.payAmount = payAmount;
    }
    
    /**
     * 业务方法：取消订单
     */
    public void cancel() {
        if (status == OrderStatus.PAID || status == OrderStatus.SHIPPED) {
            throw new IllegalStateException("已支付或已发货的订单不能取消");
        }
        this.status = OrderStatus.CANCELLED;
        this.cancelTime = LocalDateTime.now();
    }
    
    private void validateCreation() {
        if (StringUtils.isBlank(orderCode)) {
            throw new IllegalArgumentException("订单编号不能为空");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("订单金额必须大于0");
        }
    }
}
```

## 核心原则

| 原则 | 说明 |
|------|------|
| **富血模型** | 业务逻辑必须放在 DomainObject 中 |
| **禁止依赖 Cmd** | 只接收简单参数或领域数据，Convertor 负责转换 |
| **禁止在 Service 层赋值** | DomainService 只编排，不写业务逻辑 |
| **工厂方法模式** | 使用 `static create()` 方法创建对象 |

## 常见错误

| 错误 | 正确做法 |
|------|----------|
| DomainObject 依赖 Cmd | 使用简单参数，由 Convertor 转换 |
| 在 DomainService 中直接赋值 | 调用 DomainObject 的方法 |
| 业务规则写在 Service 层 | 业务规则必须在 DomainObject 中 |

## 上下游关系

| 上游 | 下游 |
|------|------|
| DomainService（通过方法调用） | 无（聚合根是领域层核心） |

## 参考

- DomainService 实现：`components/domain-service.md`
- Convertor 实现：`components/convertor.md`
