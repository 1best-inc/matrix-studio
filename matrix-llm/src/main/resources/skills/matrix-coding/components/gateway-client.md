# Gateway Client 实现指南

## 职责

外部服务网关接口，定义与外部服务交互的契约。

## 位置

```
src/main/java/xxx/domain/gateway/client/
```

## 标准模板

```java
@DomainGateway
public interface SupplierClient {
    
    /**
     * 获取运费
     */
    FreightResult getFreight(FreightRequest request);
}
```

## 设计原则

1. **出入参在 Domain 层定义**：使用 Domain 层的 DTO，不使用外部服务的模型
2. **依赖倒置**：DomainService 只依赖 Client 接口，不依赖实现

## 上下游关系

| 上游 | 下游 |
|------|------|
| DomainService | GatewayClientImpl |

## 使用示例

```java
@DomainService(domain = "Order")
public class OrderDomainService extends BaseDomainService<Order, OrderRepository> {
    private final SupplierClient supplierClient;
    
    @CommandHandler(desc = "创建订单")
    public Order createOrder(CreateOrderCmd cmd) {
        FreightRequest request = new FreightRequest(cmd.getAddress());
        FreightResult result = supplierClient.getFreight(request);
        Order order = new Order(...);
        order.setFreight(result.getFreightAmount());
        repository.save(order, cmd);
        return order;
    }
}
```

## 参考

- GatewayClientImpl 实现：`components/gateway-client-impl.md`
- DomainService 实现：`components/domain-service.md`