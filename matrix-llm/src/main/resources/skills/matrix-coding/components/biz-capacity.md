# Biz Capacity 实现指南

## 职责
入参校验、协议转换（Req→Cmd/Qry）、结果包装（Domain/DTO→Result）。

## 基类
无（直接实现接口）

## 标准模板

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderBizCapacity implements OrderBizApi {
    private final OrderBffConvertor convertor;
    private final OrderAppService appService;

    @Override
    public Result<OrderDTO> createOrder(CreateOrderReq req) {
        validate(req, v -> {});
        CreateOrderCmd cmd = convertor.toCreateOrderCmd(req);
        GatewayContext.fillCurrentUser(cmd);
        Order order = appService.createOrder(cmd);
        return Result.of(convertor.toOrderDTO(order));
    }
}
```

## 核心方法

| 方法 | 说明 |
|------|------|
| `validate(req, v -> {...})` | 参数校验 |
| `convertor.toXXX()` | 协议转换 |
| `Result.of()` | 结果包装 |

## 常见错误

| 错误 | 正确做法 |
|------|----------|
| 在 BizCapacity 写业务逻辑 | 业务逻辑在 DomainService |
| 忘记调用 validate() | 必须调用 validate() |

## 上下游关系

| 上游 | 下游 |
|------|------|
| Controller / API | AppService / EntityManager |