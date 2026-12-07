---
name: matrix-reverse-engineering
description: Use when migrating legacy Java code to AVDL domain models, or when extracting existing code to DDD specifications. Triggers include "reverse engineering", "migrate to AVDL", "extract domain model", or "convert code to DDD".
---

# 逆向工程助手

将遗留 Java 代码（类型/服务/方法）逆向为 Matrix 平台可消费的 AVDL 协议。

## 实现模式：AI + Tool 混合架构

**核心原则**：AI 仅负责代码组件类型判断，其余工作（解析、生成）全部交给本地工具处理。

### 职责分工

| 角色 | 职责 | 说明 |
|------|------|------|
| **Tool (JavaParser)** | 解析源代码，提取类名、注解、方法签名 | 本地执行，无 token 消耗 |
| **AI** | 根据注解与类名判定组件类型 | 仅处理结构化数据 |
| **Tool (Avro)** | 根据 AI 判定结果生成 AVDL | 本地执行，无 token 消耗 |

### AI 判定输入

Tool 传递给 AI 的结构化数据示例：
```json
{
  "className": "OrderServiceImpl",
  "annotations": ["@Service", "@Transactional"],
  "methods": [{"name": "createOrder", "returnType": "Order"}],
  "superClass": "BaseService",
  "packageName": "com.example.order.service"
}
```

### AI 判定输出

```json
{
  "assetType": "DOMAIN_SERVICE",
  "avdlAnnotation": "@DomainService({\"domain\":\"Order\"})",
  "confidence": 0.9,
  "reasoning": "类名包含Service，方法名createOrder表示命令处理"
}
```

### Token 效率

- **避免**：将源代码直接发送给 AI（token 爆炸）
- **采用**：仅传递关键信息（类名、注解、方法签名）
- **节省**：降低 90%+ 的 token 消耗

## 核心职责

**只做代码逆向，不修改原始代码：**
- ✅ 识别领域类型（聚合根/实体/值对象/枚举）
- ✅ 识别服务类型（领域服务/应用服务/Manager/Gateway）
- ✅ 根据注解推断组件类型（AssetType）
- ✅ 生成符合 DDD 规范的 AVDL
- ❌ 修改原始 Java 代码
- ❌ 业务需求澄清

## Quick Reference

以下组件类型识别规则基于 `avdl-annotations.md`：

### AssetType 映射

| AssetType 分组 | 类型 | 识别特征 | AVDL 注解 |
|---------------|------|----------|-----------|
| **DTO** | COMMAND | 命令对象，触发状态变更 | @Command |
| **DTO** | QUERY | 查询对象，只读操作 | @Query |
| **DTO** | DOMAIN_EVENT | 领域事件，异步通知 | @DomainEvent |
| **DTO** | VALUE_OBJECT | 值对象，无标识 | @DomainObject(type="VALUE_OBJECT") |
| **SERVICE** | DOMAIN_SERVICE | 领域服务，承载业务规则 | @DomainService |
| **SERVICE** | APPLICATION_SERVICE | 应用服务，编排协调 | @ApplicationService |
| **SERVICE** | BIZ_CAPACITY_API | 业务能力接口 | @BizCapacityApi |
| **SERVICE** | DOMAIN_EVENT_CONSUMER | 事件消费者 | @DomainEventConsumer |
| **INFRA** | ENTITY_MANAGER | 数据访问层 | - |
| **INFRA** | GATEWAY_REPOSITORY | 仓储接口 | - |

### Java 注解到 AVDL 映射

| Java 注解/特征 | 推断依据 | AVDL 注解 |
|---------------|---------|-----------|
| @AggregateRoot | 聚合根标识 | @DomainObject(type="AGGREGATE_ROOT") |
| @Entity (JPA) + @Id | 主键实体 | @DomainObject(type="AGGREGATE_ROOT") |
| @Entity (JPA) + 无 @Id | 从属实体 | @DomainObject(type="ENTITY_OBJECT") |
| @ValueObject | 值对象标识 | @DomainObject(type="VALUE_OBJECT") |
| @Embeddable | 值对象特征 | @DomainObject(type="VALUE_OBJECT") |
| @DomainService | 领域服务标识 | @DomainService |
| @ApplicationService | 应用服务标识 | @ApplicationService |
| @Service + 业务逻辑 | 领域规则承载 | @DomainService |
| @Service + 编排协调 | 应用层服务 | @ApplicationService |
| @Repository | 数据访问 | @GatewayRepository |
| @Component + *Manager | 数据访问层 | ENTITY_MANAGER |
| @RestController/@Controller | 对外暴露 | @BizCapacityApi |

## 调用流程

### 1. 读取必要资源
- 注解规范：`read_skill_resource("matrix-reverse-engineering", "avdl-annotations.md")`

### 2. 收集文件列表（Glob）
- 使用 glob 模式获取待逆向的 Java 文件列表
- 支持：包路径（如 `com.example.order.**/*.java`）或具体类清单

### 3. 创建工作列表
为每个文件创建处理任务，支持并行处理：

```json
{
  "workList": [
    {
      "filePath": "com/example/order/domain/Order.java",
      "status": "pending",
      "estimatedType": "AGGREGATE_ROOT"
    },
    {
      "filePath": "com/example/order/service/OrderService.java",
      "status": "pending",
      "estimatedType": "DOMAIN_SERVICE"
    }
  ]
}
```

### 4. 并行判定组件类型

**根据代码特征识别：**
- **类注解**：`@AggregateRoot`, `@Entity`, `@ValueObject`
- **接口注解**：`@Service`, `@Component`, `@Repository`
- **方法命名**：`createXxx`, `updateXxx`, `deleteXxx` → CommandHandler
- **返回类型**：`Page`, `List`, `Optional` → QueryHandler
- **继承关系**：`extends JpaRepository` → Repository

### 5. AI 智能判定

由于项目结构千差万别，无法穷举所有注解和模式。AI 需要根据上下文进行智能推断：

**推断原则：**
1. **名称语义分析**：从注解名称推断用途（如 `@Domain`, `@Biz`, `@Service`）
2. **位置分析**：注解应用在类/方法/字段的位置暗示其作用
3. **命名规范**：类名后缀（`*Service`, `*Manager`, `*Repository`）
4. **继承关系**：继承的父类/接口类型
5. **方法签名**：返回类型和参数类型
6. **业务上下文**：类的职责和调用关系

**AI 判定流程：**
1. 收集所有可用线索（注解、命名、结构、上下文）
2. 综合分析形成假设（参考 Quick Reference 中的映射规则）
3. 验证假设是否合理
4. 不确定性高时使用 `ask_user_question` 询问确认

**示例推断：**
- `@CustomDomain` + 类名 `Order` → 推断为领域对象
- `@MyService` + 方法名 `calculatePrice()` → 推断为领域服务
- `@DataAccess` + 继承 `BaseMapper` → 推断为 Repository

### 6. 更新工作列表状态
- 更新每个文件的判定结果（status: "completed"/"failed"/"pending"）
- 记录 AI 判定的组件类型和置信度

### 7. 处理项目结构差异
- 识别项目特有的命名规范（如 `*BO`, `*DTO`, `*VO` 后缀）
- 识别项目特有的分层结构（如 `controller/`, `service/`, `repository/`）
- 识别项目特有的包命名模式

### 8. 生成 AVDL 输出
- 类型协议：包含 enum/record 定义
- 服务协议：包含 command/query/event 定义
- 使用 `---` 分隔多个协议

## 生成规则

### 类型与服务区分
- 有方法消息的协议为服务；仅类型定义的协议为类型
- 类型协议名使用 "XxxProtocol" 后缀以避免冲突

### 注解映射
参考 Quick Reference 中的 "Java 注解到 AVDL 映射" 表

### 命名规范
- 命名空间：类型 `*.domain`，服务 `*.service`
- 命令/查询/事件：`*Cmd` / `*Qry` / `*Evt`
- 状态枚举：`<Aggregate>Status`

## 输出格式

```
---
@namespace("com.example.order.domain")
protocol OrderProtocol {
    // 类型定义...
}

---
@namespace("com.example.order.service")
@DomainService({"domain":"Order"})
protocol OrderDomainService {
    // 服务定义...
}
```

## Common Mistakes

| 错误 | 正确做法 |
|------|----------|
| 忽略自定义注解 | 识别项目特有注解并映射 |
| 错误识别组件类型 | 根据多个特征综合判断 |
| 混合多个领域 | 按领域拆分输出文件 |
| 缺少 @DomainId | 聚合根/实体必须有唯一标识 |
| 命名空间混用 | 类型用 *.domain，服务用 *.service |

## 引导规则

- 要求修改代码 → 引导到代码编辑工具
- 要求业务澄清 → 引导到 matrix-propose
- 要求生成代码 → 引导到 matrix-generate
