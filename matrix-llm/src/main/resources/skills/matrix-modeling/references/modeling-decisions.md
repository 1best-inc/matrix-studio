# 建模决策指南

> 通用 DDD 概念（聚合、实体、值对象等）AI 已具备。本指南聚焦 Titans 框架下的落地决策——**当……时，应该……**。

## 聚合设计

| 决策点 | 规则 |
|--------|------|
| 概念是聚合根还是实体？ | 有独立生命周期 + 被外部引用为入口 → 聚合根；仅在聚合内部有意义 → 实体 |
| 聚合应该多大？ | 一个事务内需要强一致的对象放同一聚合。跨聚合协调用 DomainEvent（最终一致） |
| 是否新建聚合？ | 索引：它是否有独立的状态机？是否被多个限界上下文共用？两项都否 → 可能是实体 |
| 聚合根 ID 格式 | string 类型，描述为 `@DomainId({"desc": "唯一标识"})` |

## 实体与值对象

| 决策点 | 规则 |
|--------|------|
| 概念是实体还是值对象？ | 需要跟踪生命周期、有唯一标识 → 实体；仅由属性值定义、可整体替换 → 值对象 |
| 值对象放哪个模块？ | Titus 中放 domain 模块，标注 `@DomainObject({"type":"VALUE_OBJECT"})` |
| 值对象要不要 `@DomainId`？ | 不要。值对象无独立标识 |
| 嵌套值对象怎么处理？ | 直接在 record 中声明字段类型为值对象 record 即可 |

## 领域服务 vs 应用服务

| 决策点 | 规则 |
|--------|------|
| 逻辑放在 DomainService 还是 AppService？ | 涉及聚合根状态变更/校验/不变式 → DomainService；纯编排多个服务调用 → AppService |
| 什么时候用 `@DomainMethod` 而不是 `@CommandHandler`？ | `@CommandHandler` 是对外的命令入口；`@DomainMethod` 是领域内部方法（通常不直接暴露） |
| DomainService 能调另一个 DomainService 吗？ | 避免。跨聚合协调放 AppService |
| AppService 能直接操作 Entity 吗？ | 仅读查询（Query）可以。写操作必须走 DomainService |

## CQRS 落点

| 决策点 | 规则 |
|--------|------|
| 查询走哪个路径？ | AppService/QryService → Manager（Weekend 查询）→ 返回 Entity/DTO。不经过 Domain 层 |
| 写操作走哪个路径？ | Adapter → AppService → DomainService → Repository.save() → InfraRepository → Manager.insert() |
| 查询结果类型是什么？ | 简单查询返回 Domain 对象；复杂报表返回专用 record（标注为数据模型） |
| `@QueryHandler` 放哪里？ | 仅 `@ApplicationService`。禁止放 `@DomainService` |

## 事件设计

| 决策点 | 规则 |
|--------|------|
| 什么时候发领域事件？ | 聚合状态发生业务上有意义的变更时（Created/Paid/Canceled），不是每个 setter |
| 事件命名 | `{AggregateRoot}{VerbPast}Evt`，如 `OrderCreatedEvt`、`FulfillmentFulfilledEvt` |
| 事件包含哪些字段？ | 聚合标识 + 解耦所需的最小数据集（不是聚合的全部字段） |
| 事件在哪个层发布？ | `BaseDomainService.publish()` — 在 DomainService 的方法末尾调用 |
| 事件在哪个层消费？ | `@ApplicationService` 或 `@DomainEventConsumer`，标注 `@EventHandler` |

## 状态机

| 决策点 | 规则 |
|--------|------|
| 什么时候用 `@Transition`？ | 聚合根有明确的状态流转规则时（如 CREATED→PAID→SHIPPED） |
| 状态枚举放哪里？ | 类型协议区，命名 `<Aggregate>Status`，值全大写 |
| 状态字段怎么标注？ | `@DomainState({"desc": "描述"})`，类型为状态枚举 |
| fromState/toState 的值是什么？ | 状态枚举的成员名（如 "CREATED"、"PAID"），不是数字 |

## 业务能力

| 决策点 | 规则 |
|--------|------|
| 什么时候建 BizCapacityApi？ | 需要为前端/BFF 提供聚合后的接口时。如果直接暴露服务接口即可→不需要 |
| 业务能力能否返回 Entity？ | 不能。返回的是响应结构 record（`*Resp`），字段引用 Domain 对象 |
| 1+N 编排怎么做？ | 主方法 `@ApiConnect` 委托主服务，响应 record 字段加 `@ApiConnect` 分别委托子数据 |
| 业务能力里能写条件判断吗？ | 不能。业务能力只做委托声明，不包含任何业务逻辑 |

## 文件组织

| 决策点 | 规则 |
|--------|------|
| 什么时候拆新 `.avdl` 文件？ | 每个限界上下文一个文件。如 Order 和 Invoice 是独立聚合 → 两个文件 |
| 一个文件放几个 protocol？ | 类型协议 + DomainService + ApplicationService + BizCapacity，用 `---` 分隔 |
| 跨领域引用怎么处理？ | 通过 namespace 引用，不把类型定义复制到多个文件 |
