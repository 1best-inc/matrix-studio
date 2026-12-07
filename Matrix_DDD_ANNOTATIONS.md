# Avro 到 DDD 模型转换注解规范

本文档定义了用于 Avro IDL 到 MdBlueprint DDD 模型转换的注解规范。这些注解用于标记 Avro Schema 中的元素，指导转换器生成相应的 DDD 模型组件。

## 注解分类

### 1. 类型级注解（Type-Level Annotations）

用于标记 Protocol 和 Record 的注解。

| 注解名称 | 适用元素 | 领域设计元素 | 属性 |
|---------|---------|-----------------|------|
| @CompileUnit | Record<br>Protocol | 通用资源 | - **module**: 模块名称<br>- **domain**: 所属领域<br>- **name**: 资源名称<br>- **desc**: 资源描述<br>- **type**: 资源类型（参照AssetType枚举）<br>- **template**: 模板名称 |
| @BizCapacityApi | Protocol | 业务能力API服务 | - **name**: API服务名称<br>- **desc**: API服务描述 |
| @BizCapacityService | Protocol | 业务能力服务 | - **name**: 服务名称<br>- **desc**: 服务描述 |
| @DomainService | Protocol | 领域服务 | - **domain**: 所属领域<br>- **name**: 服务名称<br>- **desc**: 服务描述 |
| @DomainObject | Record | 领域对象 | - **domain**: 所属领域<br>- **name**: 对象名称<br>- **type**: 对象类型（参照DomainObjectType枚举）<br>- **desc**: 对象描述 |
| @Command | Record | 命令 | - **domain**: 所属领域<br>- **name**: 命令名称<br>- **desc**: 命令描述 |
| @ApplicationService | Protocol | 应用服务 | - **domain**: 所属领域<br>- **name**: 服务名称<br>- **desc**: 服务描述 |
| @Query | Record | 查询 | - **domain**: 所属领域<br>- **name**: 查询名称<br>- **desc**: 查询描述 |
| @JobProcessor | Protocol | 定时任务处理器 | - **domain**: 所属领域<br>- **name**: 处理器名称<br>- **desc**: 处理器描述 |
| @DomainEventConsumer | Protocol | 领域事件消费者 | - **domain**: 所属领域<br>- **name**: 消费者名称<br>- **desc**: 消费者描述 |
| @DomainEvent | Record | 领域事件 | - **domain**: 所属领域<br>- **name**: 事件名称<br>- **desc**: 事件描述 |

### 2. 字段级注解（Field-Level Annotations）

用于标记记录字段的注解。

| 注解名称 | 适用元素 | 领域设计元素 | 适用父级元素 | 属性 |
|---------|---------|-----------------|-------------|------|
| @DomainId | Field | 领域标识 | @DomainObject | - **name**: 标识名称<br>- **desc**: 标识描述 |
| @DomainState | Field | 领域状态 | @DomainObject | - **name**: 状态字段名称<br>- **desc**: 状态描述 |
| @DomainField | Field | 领域字段 | @DomainObject | - **name**: 字段名称（默认为空）<br>- **desc**: 字段描述（默认为空）<br>- **column**: 数据库列名（默认为空，使用snake_case转换）<br>- **prefix**: 列名前缀（默认为空）<br>- **nullable**: 是否可为空（默认true）<br>- **length**: 字段长度（默认255）<br>- **precision**: 数字精度（默认0）<br>- **scale**: 数字小数位数（默认0）<br>- **type**: 字段类型（默认为空）<br>- **strategy**: 持久化策略（默认INHERIT）<br>- **template**: 模板名称（默认为空）<br>- **select**: 是否参与查询（默认true）<br>- **update**: 是否参与更新（默认true）<br>- **insert**: 是否参与插入（默认true） |

**注意**: 
- `@DomainField`注解仅用于`@DomainObject`标记的领域对象字段
- `@Command`、`@Query`、`@DomainEvent`等DTO对象不需要持久化，其字段无需使用`@DomainField`注解
- 大部分情况下无需显式使用@DomainField注解，系统会根据字段名自动应用snake_case命名规范和默认策略

### 3. 方法级注解（Method-Level Annotations）

用于标记协议消息的注解。

| 注解名称 | 适用元素 | 领域设计元素 | 适用父级元素 | 属性 |
|---------|---------|-----------------|-------------|------|
| @DomainMethod | Message | 领域方法 | @DomainService<br>@ApplicationService | - **name**: 方法名称<br>- **desc**: 方法描述<br>- **template**: 模板名称<br>- **steps**: 执行步骤数组 |
| @CommandHandler | Message | 命令处理器 | @DomainService<br>@ApplicationService | - **name**: 处理器名称<br>- **desc**: 处理器描述<br>- **template**: 模板名称<br>- **steps**: 执行步骤数组 |
| @QueryHandler | Message | 查询处理器 | @ApplicationService | - **name**: 处理器名称<br>- **desc**: 处理器描述<br>- **template**: 模板名称 |
| @EventHandler | Message | 事件处理器 | @ApplicationService<br>@DomainEventConsumer | - **name**: 处理器名称<br>- **desc**: 处理器描述<br>- **template**: 模板名称 |
| @Scheduler | Message | 调度器 | @JobProcessor | - **name**: 调度器名称<br>- **cron**: Cron表达式<br>- **desc**: 调度器描述 |
| @Transition | Message | 状态转换 | @DomainService | - **name**: 转换名称<br>- **desc**: 转换描述<br>- **fromState**: 源状态（必需）<br>- **toState**: 目标状态（必需）<br>- **event**: 转换产生的事件 |
| @Steps | Message | 执行步骤 | 任何方法 | - **value**: 步骤数组 |

## DomainObjectType 枚举

@DomainObject注解的type属性使用以下枚举值：

| 枚举值 | 描述 | 对应AssetType |
|--------|------|---------------|
| ENTITY_OBJECT | 实体对象 | DOMAIN_OBJECT |
| AGGREGATE_ROOT | 聚合根 | DOMAIN_OBJECT |
| VALUE_OBJECT | 值对象 | DOMAIN_OBJECT |

## AssetType 枚举

@CompileUnit注解的type属性使用以下枚举值，按分组组织：

### DTO类型（AssetGroup.DTO）
- **REQUEST**: 请求对象
- **DTO**: 数据传输对象
- **COMMAND**: 命令对象
- **QUERY**: 查询对象
- **VALUE_OBJECT**: 值对象
- **DOMAIN_EVENT**: 领域事件
- **DOMAIN_OBJECT**: 领域对象
- **DATA_MODEL**: 数据模型
- **ENTITY_MODEL**: 实体模型

### 服务类型（AssetGroup.SERVICE）
- **BIZ_CAPACITY_API**: 业务能力接口
- **BIZ_CAPACITY_CONTROLLER**: 业务能力控制器
- **BIZ_CAPACITY_DUBBO**: 业务能力Dubbo服务
- **APPLICATION_SERVICE**: 应用服务
- **DOMAIN_SERVICE**: 领域服务
- **DOMAIN_EVENT_CONSUMER**: 事件消费者
- **JOB_PROCESSOR**: 定时任务处理器

### 基础设施类型（AssetGroup.INFRA）
- **CONVERTOR**: 转换器
- **ENUM**: 枚举
- **GATEWAY_CLIENT**: 网关客户端接口
- **GATEWAY_REPOSITORY**: 仓储接口
- **DATABASE_ENTITY**: 数据库实体
- **DATABASE_MAPPER**: MyBatis Mapper
- **GATEWAY_CLIENT_IMPL**: 网关客户端实现
- **GATEWAY_REPO_IMPL**: 仓储实现
- **ENTITY_MANAGER**: 实体管理器
- **RPC_WRAPPER**: RPC包装器
- **EXTENSION_POINT**: 扩展点
- **EXTENSION**: 扩展实现

### @Steps 注解详细说明

`@Steps` 注解用于定义方法的执行步骤，为AI代码生成提供业务逻辑上下文。

### 设计理念

- **AI友好**: 为AI代码生成工具提供结构化的业务逻辑描述
- **可读性**: 提高代码的可读性和文档化程度
- **简洁性**: 使用简单的字符串数组描述步骤
- **扩展性**: 为未来的复杂步骤定义预留扩展空间

### 使用方式

#### 1. 独立使用@Steps注解
```avro
@Steps(["验证用户权限", "检查订单状态", "执行退款操作", "发送通知"])
@CommandHandler({"name": "processRefund"})
void processRefund(RefundCommand command);
```

#### 2. 在@CommandHandler中使用steps属性
```avro
@CommandHandler({
  "name": "createOrder", 
  "steps": ["验证用户信息", "检查库存", "创建订单", "发送确认"]
})
Order createOrder(CreateOrderCommand command);
```

#### 3. 在@DomainMethod中使用steps属性
```avro
@DomainMethod({
  "name": "calculateDiscount",
  "steps": ["获取用户等级", "应用折扣规则", "计算最终价格"]
})
Decimal calculateDiscount(UserId userId, Amount amount);
```

### 优先级规则

当方法同时使用@Steps注解和方法注解的steps属性时：
1. **@Steps注解优先级最高**
2. **@CommandHandler的steps属性次之**
3. **@DomainMethod的steps属性最低**

## DDD 完整模式示例

### Avro Schema 定义

```avro
@namespace("com.example.order")
protocol OrderManagement {

  // 订单聚合根
  @DomainObject({"domain": "OrderManagement", "name": "Order", "type": "AGGREGATE_ROOT", "desc": "订单聚合根"})
  record Order {
    @DomainId({"name": "orderId", "desc": "订单唯一标识"})
    string id;
    
    @DomainState({"name": "status", "desc": "订单状态"})
    string status;
    
    string customerId;
    double totalAmount;
    long createdAt;
    long updatedAt;
    
    @DomainField({"strategy": "EMBEDDED"})
    array<OrderItem> items;
  }
  
  // 订单项值对象
  @DomainObject({"domain": "OrderManagement", "name": "OrderItem", "type": "VALUE_OBJECT", "desc": "订单项值对象"})
  record OrderItem {
    string productId;
    string productName;
    int quantity;
    double price;
  }
  
  // 客户实体
  @DomainObject({"domain": "OrderManagement", "name": "Customer", "type": "ENTITY_OBJECT", "desc": "客户实体"})
  record Customer {
    @DomainId({"name": "customerId", "desc": "客户唯一标识"})
    string id;
    
    string name;
    string email;
    string phone;
    
    @DomainField({"length": 500})
    string address;
  }
  
  @Command({"domain": "OrderManagement", "name": "CreateOrderCommand", "desc": "创建订单命令"})
  record CreateOrderCommand {
    string customerId;
    array<OrderItem> items;
  }
  
  @DomainEvent({"domain": "OrderManagement", "name": "OrderCreated", "desc": "订单创建事件"})
  record OrderCreated {
    string orderId;
    string customerId;
    double totalAmount;
    long createdAt;
  }
  
  @Query({"domain": "OrderManagement", "name": "OrderQuery", "desc": "订单查询"})
  record OrderQuery {
    string customerId;
    string status;
    long startDate;
    long endDate;
  }
}
```

这样简化后的代码更加清晰，让用户专注于注解的使用方式，而不是被冗余的注释分散注意力。