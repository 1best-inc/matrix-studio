# Entity Manager 实现指南

## 职责

数据库 CRUD 操作，继承 `RepositorySupport` 获得完整的 CRUD + 分页能力。

## 基类

```java
RepositorySupport<M, T>
```

## 标准模板

```java
@Component
@RequiredArgsConstructor
public class OrderEntityManager extends RepositorySupport<OrderMapper, OrderEntity> {
    
    public OrderEntity findByCode(String tenantCode, String orderCode) {
        Weekend<OrderEntity> weekend = Weekend.of(OrderEntity.class);
        weekend.weekendCriteria()
                .andEqualTo(OrderEntity::getTenantCode, tenantCode)
                .andEqualTo(OrderEntity::getOrderCode, orderCode);
        return findOneByExample(weekend);
    }
    
    public Pagination<OrderEntity> pageOrders(BasePageQuery qry) {
        Weekend<OrderEntity> weekend = Weekend.of(OrderEntity.class);
        // 拼接查询条件...
        return pageEx(() -> mapper.selectByExample(weekend), qry);
    }
}
```

## 核心方法

继承自 `RepositorySupport` 的方法：

| 方法 | 说明 |
|------|------|
| `insert()` / `insertSelective()` | 插入 |
| `updateById()` / `updateByIdSelective()` | 更新 |
| `removeById()` / `deleteByExample()` | 删除 |
| `findById()` / `findOneByExample()` / `listByExample()` | 查询 |
| `page()` / `pageEx()` | 分页查询 |

**详细说明**：`specs/repository-support.md`

## 上下游关系

| 上游 | 下游 |
|------|------|
| ApplicationService / GatewayRepoImpl | Mapper / Entity |

## 设计原则

1. **只操作 Entity 层**：不接触 Domain 对象
2. **继承 RepositorySupport**：获得完整的 CRUD 能力
3. **分页查询统一使用 `page()`**：返回 `Pagination<T>`
4. **自定义查询用 `Weekend`**：tk.mybatis 的 Example 构造器

## 参考

- RepositorySupport 基类：`specs/repository-support.md`
- GatewayRepoImpl 实现：`components/gateway-repo-impl.md`