# RepositorySupport — Entity Manager 基类指南

## 概述

所有 EntityManager 类都继承自 `RepositorySupport<M, T>`，自动获得完整的 CRUD + 分页能力。

## 类型参数

```java
public abstract class RepositorySupport<M extends GenericMapper<T>, T extends BaseEntity>
```

| 参数 | 约束 | 含义 |
|------|------|------|
| `M` | `extends GenericMapper<T>` | 实体 Mapper，由 Spring 自动注入 |
| `T` | `extends BaseEntity` | 数据库实体 |

**注入的 Mapper：**
```java
@Autowired
protected M mapper;
```

## CRUD 方法

### 创建（Insert）

| 方法 | 返回值 | 说明 |
|------|--------|------|
| `insert(T entity, hasTransactor)` | `boolean` | 插入完整实体，自动执行 `preCreate` + `preUpdate` |
| `insertSelective(T entity, hasTransactor)` | `boolean` | 插入非空字段 |
| `batchInsert(List<T> entities, hasTransactor)` | `boolean` | 批量插入 |
| `batchInsertSelective(List<T> entities, hasTransactor)` | `boolean` | 批量插入非空字段 |

### 删除（Delete）

| 方法 | 返回值 | 说明 |
|------|--------|------|
| `removeById(Serializable id)` | `boolean` | 按主键删除 |
| `deleteByExample(Object example)` | `int` | 按条件删除，返回影响行数 |

### 更新（Update）

| 方法 | 返回值 | 说明 |
|------|--------|------|
| `updateById(T entity, hasTransactor)` | `boolean` | 按主键更新全部字段，自动执行 `preUpdate` |
| `updateByIdSelective(T entity, hasTransactor)` | `boolean` | 按主键更新非空字段 |
| `batchUpdateById(List<T> entities, hasTransactor)` | `boolean` | 批量按主键更新 |
| `updateByExample(T entity, Object example)` | `int` | 按条件更新全部字段 |
| `updateByExampleSelective(T entity, Object example)` | `int` | 按条件更新非空字段 |

### 查询（Select）

| 方法 | 返回值 | 说明 |
|------|--------|------|
| `findById(Serializable id)` | `T` | 按主键查询 |
| `findOneByExample(Object example)` | `T` | 按条件查询单条 |
| `listByExample(Object example)` | `List<T>` | 按条件查询列表，默认限制 500 条 |
| `listByExample(Object example, int limit)` | `List<T>` | 按条件查询列表，指定上限 |
| `countByExample(Object example)` | `long` | 按条件计数 |
| `existsByExample(Object example)` | `boolean` | 按条件判断是否存在 |

**注意**：`listByExample` 强制分页限制（500 条）防止全表扫描。

## 分页查询

基于 PageHelper，返回 `Pagination<T>`。

| 方法 | 返回值 | 说明 |
|------|--------|------|
| `page(ISelect select, int pageIndex, int pageSize)` | `Pagination<T>` | 标准分页，`pageIndex` 从 1 开始 |
| `page(ISelect select, BasePageQuery qry)` | `Pagination<T>` | 从 Query 对象获取分页参数 |
| `<E> pageEx(ISelect select, int pageIndex, int pageSize)` | `Pagination<E>` | 泛型覆盖分页 |
| `<E> pageEx(ISelect select, BasePageQuery qry)` | `Pagination<E>` | 泛型覆盖 + Query 参数 |

**使用示例：**
```java
Pagination<OrderEntity> result = page(
    () -> mapper.selectByExample(example),
    1, 20
);
```

**Pagination<T> 结构：**
```java
public class Pagination<T> {
    private long total;      // 总记录数
    private int page;        // 当前页码（1-based）
    private int size;        // 每页大小
    private List<T> data;    // 当前页数据
    
    public int pages();      // 总页数
}
```

## 生命周期钩子

`BaseEntity` 定义了两个钩子方法，EntityManager 层自动调用：

```java
// insert / insertSelective 时自动调用
entity.preCreate(hasTransactor);   // 填充 createBy, createTime
entity.preUpdate(hasTransactor);   // 填充 updateBy, updateTime

// updateById / updateByIdSelective 时自动调用
entity.preUpdate(hasTransactor);   // 更新 updateBy, updateTime
```

## 扩展 Mapper 接口

`GenericMapper<T>` 继承自多个 tk.mybatis 接口，支持：
- 基础 CRUD：`selectByPrimaryKey`, `insert`, `updateByPrimaryKey`, `deleteByPrimaryKey`
- 条件查询：`selectByExample`, `selectOneByExample`, `selectCountByExample`
- 批量操作：`batchUpdate`, `insertList`, `batchUpsert`

所有方法均可通过 `mapper.xxx()` 直接调用。

## 使用示例

```java
@Component
@RequiredArgsConstructor
public class OrderEntityManager extends RepositorySupport<OrderMapper, OrderEntity> {

    public OrderEntity findBy(String tenantCode, String orderCode) {
        Weekend<OrderEntity> weekend = Weekend.of(OrderEntity.class);
        weekend.weekendCriteria()
                .andEqualTo(OrderEntity::getTenantCode, tenantCode)
                .andEqualTo(OrderEntity::getOrderCode, orderCode);
        return findOneByExample(weekend);
    }

    public Pagination<OrderEntity> pageOrders(BasePageQuery qry) {
        Weekend<OrderEntity> weekend = Weekend.of(OrderEntity.class);
        // 拼接查询条件...
        return page(() -> mapper.selectByExample(weekend), qry);
    }
}
```

## 核心要点

1. **EntityManager 只操作 Entity 层**：不接触 Domain 对象
2. **GatewayRepoImpl 调用 EntityManager**：完成持久化，再通过 Convertor 转为 Domain 对象
3. **分页查询统一使用 `page()`**：返回 `Pagination<T>`
4. **自定义查询用 `Weekend`**：tk.mybatis 的 Example 构造器

## 参考

- EntityManager 实现：`components/entity-manager.md`
- GatewayRepoImpl 实现：`components/gateway-repo-impl.md`