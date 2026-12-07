# Application Service 实现指南

## 职责

1. **多领域服务编排**：协调多个 DomainService 完成复杂业务流程
2. **领域查询服务**：查询操作的编排（不经过 DomainService）
3. **领域事件处理逻辑**：监听并处理领域事件

## 基类
```java
BaseApplicationService
```

## 标准模板

### 1. 多领域服务编排

```java
@Slf4j
@Service
@RequiredArgsConstructor
@ApplicationService(domain = "Order")
public class OrderApplicationService extends BaseApplicationService {
    private final OrderDomainService orderDomainService;
    private final InvoiceDomainService invoiceDomainService;

    @MultiTransactional
    public Order createOrderWithInvoice(CreateOrderCmd cmd) {
        Order order = orderDomainService.createOrder(cmd);
        invoiceDomainService.createInvoices(order, cmd);
        return order;
    }
}
```

### 2. 领域查询服务

QueryHandler 是查询操作的入口，分为分页查询和详情查询。

**调用链**：`BizCapacity → ApplicationService → EntityManager`

**⚠️ 重要**：
1. 查询不经过 DomainService，直接调用 EntityManager
2. **❌ 绝对禁止在 AppService 中使用 Weekend**，查询条件必须封装在 EntityManager 层

```java
@Slf4j
@Service
@RequiredArgsConstructor
@ApplicationService(domain = "Order")
public class OrderApplicationService extends BaseApplicationService {
    private final OrderEntityManager orderEntityManager;
    private final OrderAppConvertor convertor;

    @QueryHandler(desc = "分页查询订单")
    public Pagination<OrderDTO> pageOrder(PageOrderQry qry) {
        // 1. 参数校验
        validate(qry, v -> v.notBlank("customerId", "客户ID不能为空"));
        // 2. 直接调用 EntityManager（查询条件在 EntityManager 层封装）
        Pagination<OrderEntity> result = orderEntityManager.pageOrders(qry);
        // 3. 转换为 DTO
        return convertor.toPageDto(result);
    }

    @QueryHandler(desc = "查询订单详情")
    public OrderDTO findOrder(FindOrderQry qry) {
        // 1. 参数校验
        validate(qry, v -> v.notBlank("orderId", "订单ID不能为空"));
        // 2. 直接调用 EntityManager
        OrderEntity entity = orderEntityManager.findById(qry.getOrderId());
        // 3. 转换为 DTO
        return convertor.toDto(entity);
    }
}
```

**EntityManager 封装示例**（查询条件在此层构建）：
```java
@Component
public class OrderEntityManager extends RepositorySupport<OrderMapper, OrderEntity> {
    
    public Pagination<OrderEntity> pageOrders(PageOrderQry qry) {
        Weekend<OrderEntity> weekend = Weekend.of(OrderEntity.class);
        // ✅ 查询条件在 EntityManager 层构建
        if (StringUtils.isNotBlank(qry.getCustomerId())) {
            weekend.weekendCriteria().andEqualTo(OrderEntity::getCustomerId, qry.getCustomerId());
        }
        return page(() -> mapper.selectByExample(weekend), qry);
    }
}
```

### 3. 领域事件处理逻辑

```java
@Slf4j
@Service
@RequiredArgsConstructor
@ApplicationService(domain = "Order")
public class OrderApplicationService extends BaseApplicationService {
    private final NotificationGatewayClient notificationClient;

    @EventHandler
    @MultiTransactional
    public void handleOrderCreated(OrderCreatedEvt event) {
        log.info("处理订单创建事件：orderId={}", event.getOrderId());
        notificationClient.sendOrderCreatedNotification(event.getOrderId());
    }
}
```

## 核心方法

| 方法 | 说明 |
|------|------|
| `@MultiTransactional` | 跨聚合事务 |
| 调用各 DomainService | 编排业务 |
| `@QueryHandler` | 查询处理 |
| `@EventHandler` | 事件处理 |

## 常见错误

| 错误 | 正确做法 |
|------|----------|
| 单聚合操作也用 @MultiTransactional | 单聚合不需要 |
| 在 ApplicationService 写业务规则 | 业务规则在 DomainService |
| 查询操作经过 DomainService | 查询直接调用 EntityManager |

## 上下游关系

| 上游 | 下游 |
|------|------|
| BizCapacity / JobProcessor / DomainEventConsumer | DomainService / EntityManager |