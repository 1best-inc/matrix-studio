---
name: matrix-modeling
description: Use when converting design documents to AVDL domain models, or when defining aggregates, entities, value objects, services, and business capacities. Triggers include "create domain model", "generate AVDL", "define business capacity", or "modeling from design".
allowed_tools: write_file,read_file,edit_file,check_avdl
---

根据设计文档生成领域对象、服务契约、事件与查询的"带注解扩展的 AVDL 脚本"。

## 核心职责

**只做领域建模，不生成代码：**
- ✅ 聚合根、实体、值对象、领域服务
- ✅ 命令、查询、事件定义
- ✅ 业务能力定义（BizCapacityApi）
- ❌ Java/Kotlin 代码实现
- ❌ 业务逻辑实现
- ❌ 业务需求澄清（由 matrix-propose 负责）

## 参考资源加载优先级

| 优先级 | 文件 | 何时加载 |
|--------|------|----------|
| **1** | `references/self-check-checklist.md` | ⚠️ **每次输出后、调用 check_avdl 前必读** |
| 2 | `references/modeling-decisions.md` | **概念归属不明确时**（聚合根/实体/VO 判断、服务分工、事件设计） |
| 3 | `examples/Order.avdl` | 首次建模或不确定语法格式时 |
| 4 | `references/avdl-annotations.md` | 不确定某个注解的属性时 |
| 5 | `references/biz-capacity-design.md` | 定义 BizCapacityApi 时 |
| 6 | `references/architecture-overview.md` | 需要理解 CQRS 落点或分层职责时 |
| 7 | `references/protocol-separation.md` / `layers-overview.md` | 文件结构不确定时 |

## 调用流程

### 1. 读取参考示例（按需）
首次建模时读取 `examples/Order.avdl` 确认语法格式。**所有注解必须使用 map 语法。**

### 2. 提取领域模型
从设计文档识别：枚举、聚合根、实体、值对象

### 3. 应用设计原则
- **复用原则**：响应结构优先引用领域模型类型
- **编排原则**：保持立体嵌套，不扁平化
- **单一职责**：查询/命令方法分离
- **能力与服务分离**：业务能力不写业务逻辑
- **模型字典优先**：使用设计文档中的模型字典命名
- **增量建模**：保留现有内容，仅增量添加。新类型添加到对应 protocol 区块，不新建重复的 protocol。如遇到结构冲突，询问用户。

### 4. 输出 AVDL 文件
输出到 `design/<Domain>.avdl`。

### 5. ⚠️ 自检（必做）
**调用 check_avdl 之前，必须加载 `references/self-check-checklist.md` 并逐条通过。** 这 11 大类约束不会被 check_avdl 的语法解析器检测到——只有人工/Agent 自查才能保证。

### 6. 语法校验与修复
调用 `check_avdl(avdlPath)` 校验语法。失败时根据错误信息修复，然后回到步骤 5 重新自检。

## 注解语法速查

> ⚠️ 所有示例使用 map 语法 `{"key":"val", ...}`。禁止 `key=val` 键值对语法。

### 类型级注解

| 用途 | 正确写法 |
|------|----------|
| 聚合根 | `@DomainObject({"domain":"Order", "type":"AGGREGATE_ROOT"})` |
| 实体 | `@DomainObject({"domain":"Order", "type":"ENTITY_OBJECT"})` |
| 值对象 | `@DomainObject({"domain":"Order", "type":"VALUE_OBJECT"})` |
| 领域服务 | `@DomainService({"domain":"Order"})` |
| 应用服务 | `@ApplicationService({"domain":"Order"})` |
| 业务能力 | `@BizCapacityApi({"name":"订单业务能力"})` |

### 字段级注解

| 用途 | 正确写法 |
|------|----------|
| 领域标识 | `@DomainId({"desc": "唯一标识"})` |
| 领域状态 | `@DomainState({"desc": "订单状态"})` |
| 领域字段 | `@DomainField({"desc": "字段说明", "nullable": false})` |

### 方法级注解

> ⚠️ `template="PLAN_TASK_MARKER"` + `steps`：为 AI（matrix-coding）生成代码提供执行步骤指引

| 用途 | 正确写法 | 备注 |
|------|----------|------|
| 命令处理 | `@CommandHandler({"desc": "创建订单", "template": "PLAN_TASK_MARKER", "steps": ["参数校验", "数据转换", "业务处理", "数据持久化"]})` | `template` 固定为 `"PLAN_TASK_MARKER"`，`steps` 定义执行步骤供代码生成 |
| 查询处理 | `@QueryHandler({"desc": "分页查询", "template": "PLAN_TASK_MARKER", "steps": ["参数校验", "透传调用Manager"]})` | 同上，查询类方法透传调用 Manager |
| 事件处理 | `@EventHandler({"desc": "订单创建事件处理"})` | 无需 steps |
| 状态转换 | `@Transition({"name": "支付", "fromState": "CREATED", "toState": "PAID", "event": "OrderPaidEvt"})` | 状态机转换 |
| 业务委托 | `@ApiConnect({"target": "OrderService.pageOrder"})` | 委托到其他服务方法 |

### 消息定义

| 用途 | 正确写法 | 命名后缀 |
|------|----------|----------|
| 命令 | `@Command({"domain":"Order"})` | `Cmd` |
| 查询 | `@Query({"domain":"Order"})` | `Qry` |
| 事件 | `@DomainEvent({"domain":"Order"})` | `Evt` |

## 关键约束

- 聚合根/实体必须且仅包含一个 `@DomainId`
- 状态字段必须标注 `@DomainState`，类型引用状态枚举
- 状态枚举命名：`<Aggregate>Status`，值全大写
- DTO（Command/Query/Event）不加 `@DomainId` / `@DomainState` / `@DomainField`
- `@QueryHandler` 仅用于 `@ApplicationService`，不可用于 `@DomainService`
- `@CommandHandler` 通常用于 `@DomainService`
- 多参数注解使用 map 语法，禁止 `key=val`
- 类型、服务、业务能力以 `---` 分隔，各区块独立 `@namespace`
- 命名空间：类型 `*.domain`、服务 `*.service`、能力 `*.capacity`
- Command/Query/Event 分别使用 `*.command` / `*.query` / `*.event` 子命名空间
- 方法签名引用的类型必须可解析（同文件或同 namespace）
- `@ApiConnect` target 指向的 service.method 须存在
- BizCapacity 响应 record 字段级 `@ApiConnect` 仅用于 BizCapacity 的专用 record

## Common Mistakes

| 错误 | 正确做法 |
|------|----------|
| 使用键值对语法 `type=AGGREGATE_ROOT` | 使用 map 语法 `{"type":"AGGREGATE_ROOT"}` |
| 聚合根缺 `@DomainId` | 必须包含且仅包含一个 `@DomainId` |
| 状态字段缺 `@DomainState` | 状态字段必须标注 `@DomainState` |
| `@QueryHandler` 放在 `@DomainService` | `@QueryHandler` 仅用于 `@ApplicationService` |
| DTO 上添加 `@DomainId` / `@DomainField` | DTO 不加持久化注解 |
| `@CommandHandler` 放在 `@ApplicationService` 但承载领域规则 | 领域规则应在 `@DomainService` 中 |
| 协议间缺 `---` 分隔或分隔后缺 `@namespace` | 每个 `---` 后的 protocol 独立标注 `@namespace` |
| 混用命名空间后缀 | 类型 `.domain`、服务 `.service`、能力 `.capacity` |
| 方法返回类型不可解析 | 同名文件或同命名空间内需可找到定义 |
| 在 BizCapacity 中写业务逻辑 | BizCapacity 只做委托声明，逻辑在 service 中 |
| 覆盖已有 AVDL 定义 | 增量建模，保留现有内容，新类型追加到对应区块 |
| 枚举名不规范 | 状态枚举用 `<Aggregate>Status`，值全大写加下划线 |
| `@ApiConnect` target 指向不存在的方法 | 确保 target 方法在同文件 service protocol 中已定义 |
| 字段级 `@ApiConnect` 写在领域 record 上 | 仅用于 BizCapacity 的响应 record |
| 消息 record 缺少命名后缀 | Command→`Cmd`、Query→`Qry`、Event→`Evt` |

## 输出规范速查

| 元素 | 必须标注 |
|------|----------|
| 领域类型 | `@DomainObject({"domain":"X", "type":"..."})` |
| 领域服务 | `@DomainService({"domain":"X"})` |
| 应用服务 | `@ApplicationService({"domain":"X"})` |
| 命令消息 | `@Command({"domain":"X"})` record（命名 `*Cmd`） |
| 查询消息 | `@Query({"domain":"X"})` record（命名 `*Qry`） |
| 事件消息 | `@DomainEvent({"domain":"X"})` record（命名 `*Evt`） |
| 业务能力 | `@BizCapacityApi({"name":"..."})` protocol |
