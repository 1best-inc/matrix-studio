# Mapper 实现指南

## 职责

MyBatis Mapper 接口，继承 `GenericMapper<T>` 获得基础 CRUD 能力。

## 标准模板

```java
// ✅ 非 join 查询使用 Weekend，无需自定义方法
public interface OrderMapper extends GenericMapper<OrderEntity> {
    // 只有 join 查询才需要在这里定义方法
}
```

## 何时自定义方法

**只有 join 查询才需要定义**：

```java
public interface OrderMapper extends GenericMapper<OrderEntity> {
    List<OrderDTO> selectOrderWithItems(@Param("tenantCode") String tenantCode);
}
```

## 设计原则

1. **非 join 查询用 Weekend**：单表查询无需自定义
2. **join 查询才写 SQL**：复杂查询在 XML 中定义
3. **继承 GenericMapper**：获得完整 CRUD（详见 `specs/repository-support.md`）
4. **分页配合 PageHelper**

## 参考

- `components/entity.md`
- `components/entity-manager.md`
- `specs/repository-support.md`
