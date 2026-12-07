# Gateway Repository Impl 实现指南

## 职责
领域仓储接口的实现，负责 Domain ↔ Entity 转换和持久化。

## 基类
实现 Repository 接口

## 标准模板

```java
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderGatewayRepoImpl implements OrderRepository {
    private final OrderEntityManager manager;
    private final OrderDomainConvertor convertor;

    @Override
    public void save(Order order, Object context) {
        OrderEntity entity = convertor.toEntity(order);
        manager.insert(entity);
    }

    @Override
    public Order findById(String orderId) {
        OrderEntity entity = manager.selectByPrimaryKey(orderId);
        return convertor.toOrder(entity);
    }
}
```

## 常见错误

| 错误 | 正确做法 |
|------|----------|
| 在 Repository 写业务逻辑 | 业务逻辑在 DomainService |
| 忘记加 @Component | 必须加，否则 Spring 不扫描 |

## 上下游关系

| 上游 | 下游 |
|------|------|
| DomainService | EntityManager / Entity |