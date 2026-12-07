# Convertor 实现指南

## 职责
对象转换（Cmd/Qry→Domain、Domain→DTO、Entity→DTO 等）。

## 基类
MapStruct 接口

## 标准模板

```java
@Mapper(componentModel = "spring")
public interface OrderConvertor {
    OrderConvertor INSTANCE = Mappers.getMapper(OrderConvertor.class);

    Order toOrder(CreateOrderCmd cmd);
    OrderDTO toOrderDTO(Order order);
    OrderEntity toEntity(Order order);
}
```

## 常见错误

| 错误 | 正确做法 |
|------|----------|
| 在 Convertor 中写业务逻辑 | 业务逻辑在 DomainService |
| 使用 default 方法实现转换 | 只用接口方法 |

## 上下游关系

| 上游 | 下游 |
|------|------|
| BizService / DomainService / Manager | 各种数据对象 |
