# Entity 实现指南

## 职责

数据库实体类，映射数据库表结构，继承 `GenericEntity`。

## 标准模板

```java
@Data
@Table(name = "t_order")
public class OrderEntity extends GenericEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "order_code", nullable = false, length = 64)
    private String orderCode;
    
    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;
    
    // ⚠️ 枚举类型必须使用自定义 TypeHandler
    @ColumnType(column="status", typeHandler = OrderStatusTypeHandler.class)
    private OrderStatus status;
}
```

## 核心注解（tk.mybatis / JPA）

| 注解 | 用途 |
|------|------|
| `@Table(name = "...")` | 数据库表名 |
| `@Id` | 主键字段 |
| `@GeneratedValue(strategy = GenerationType.IDENTITY)` | 主键自增 |
| `@Column(name = "...")` | 字段映射（含 nullable、length、precision、scale） |

## GenericEntity 字段

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | Long | 主键 |
| `creator` | String | 创建人 |
| `gmtCreate` | Date | 创建时间 |
| `modifier` | String | 更新人 |
| `gmtModified` | Date | 更新时间 |

## 生命周期钩子

`GenericEntity` 自动调用：

| 钩子 | 调用时机 | 作用 |
|------|----------|------|
| `preCreate()` | 插入时 | 填充 creator、gmtCreate、modifier、gmtModified |
| `preUpdate()` | 更新时 | 填充 modifier、gmtModified |

## 设计原则

1. **JPA 标准注解**：`@Entity`, `@Table`, `@Id`, `@Column`
2. **参数校验完整**：所有字段添加校验注解
3. **继承 GenericEntity**：获得基础字段和生命周期钩子

## 枚举类型处理规则

### 规则说明

| 做法 | 是否正确 | 说明 |
|------|----------|------|
| `@ColumnType(typeHandler = BaseEnumTypeHandler.class)` | ❌ 错误 | **禁止**直接使用 BaseEnumTypeHandler |
| `@ColumnType(typeHandler = XxxTypeHandler.class)` | ✅ 正确 | 创建继承 BaseEnumTypeHandler 的自定义 Handler |
| `private String status;` + Convertor 转换 | ✅ 正确 | 使用 String 存储，在 Convertor 中处理转换 |

### 自定义 TypeHandler 写法

```java
package com.example.order.database.handlers;

import com.example.common.handlers.BaseEnumTypeHandler;
import com.example.order.constant.OrderStatus;

public class OrderStatusTypeHandler extends BaseEnumTypeHandler<OrderStatus> {
    public OrderStatusTypeHandler() {
        super(OrderStatus.class);
    }
}
```

### 目录结构

```
database/
├── entity/           # 实体类
├── mapper/           # Mapper 接口
└── handlers/         # TypeHandler（枚举类型处理）
    └── OrderStatusTypeHandler.java
```

## 参考

- `components/entity-manager.md`
- `specs/repository-support.md`