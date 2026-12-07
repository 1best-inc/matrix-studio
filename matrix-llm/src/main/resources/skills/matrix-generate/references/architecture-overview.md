# Matrix Framework - 架构规范

## 一、核心设计原则

### 1.1 架构模式
- **CQRS**：读写分离，Command使用领域模型，Query使用数据模型
- **DDD**：领域驱动设计，核心逻辑集中在domain层
- **依赖倒置**：domain层定义Gateway接口，infrastructure层实现

### 1.2 三层模型
| 模型类型 | 定义位置 | 用途 |
|---------|---------|------|
| **DTO** | api/adapter | 外部交互（接口参数、MQ消息、Job参数） |
| **Domain** | domain | 业务逻辑（聚合根、实体、值对象） |
| **Entity** | infrastructure | 数据存储（表实体、ES文档、Redis等） |

---

## 二、模块分层职责
- adapter-bff → 前端适配（用户态、权限校验、入参校验）
- adapter-bg → 后端适配（MQ消费、Job任务）
- api → 对外Dubbo接口（轻依赖）
- application → 应用服务（流程编排、Query处理）
- domain → 领域层（核心业务逻辑、Gateway接口）
- infrastructure → 基础设施（数据访问、Gateway实现）
- client → 共享定义（Command、Query、Event）

---

## 三、各层详细规范

### 3.1 Adapter层（有状态）
**职责**：协议适配、用户态获取、权限校验、入参校验
- `adapter-bff`：通过 `GatewayContext.currentUser()` 获取用户信息，透传至Command
- `adapter-bg`：处理MQ消费、ZSS任务
- **禁止**：业务逻辑写在此层

### 3.2 Application层（无状态）
**职责**：跨领域/多聚合编排、Query处理
- **Command路径**：编排多个DomainService
- **Query路径**：直接使用infrastructure的Manager查询，返回 `Page<Entity>`
- **禁止**：持有用户状态、登录信息

### 3.3 Domain层（无状态）
**职责**：核心业务逻辑、领域模型、Gateway接口定义
- **Aggregate**：聚合根，继承 `AggregateRoot`，包含业务方法（如 `deposit(amount)`）
- **DomainService**：处理聚合根加载、Gateway调用、持久化编排
- **Gateway**：接口定义（client/repository），**仅domain层可使用**
- **禁止**：引用外部SDK、持有Spring上下文、包含用户状态

### 3.4 Infrastructure层
**职责**：Gateway实现、数据访问（Mapper、ES、Redis）
- **Manager**：数据访问封装，返回Entity
- **GatewayImpl**：实现domain层定义的Gateway接口
- **禁止**：包含业务逻辑

---

## 四、代码执行规范（CQRS）

### Command（写）
```text
Adapter: Result<XXXDTO> add(AddXXXReq req);
↓ 转换Command
DomainService: void handle(AddXXXCmd cmd);
↓ 领域逻辑处理
Repository: boolean save(XXXAddedEvt evt);
↓ 持久化
Manager: boolean save(XXXEntity entity);
```

### Query（读）
```text
Adapter: PageResult<XXXDTO> page(PageXXXReq req);
↓ 转换Query
AppService: Page<XXXEntity> handle(PageXXXQry qry);
↓ 查询
Manager: Page<XXXEntity> page(Page page, Condition cond);
```
---

## 五、命名规范

### 5.1 类命名
| 模块                     | 命名规则                           | 示例                      |
|------------------------|--------------------------------|-------------------------|
| adapter/api            | `XxxApi`                       | `CustomerApi`           |
| adapter/consumer       | `XxxConsumer`                  | `OrderConsumer`         |
| application/service    | `XxxAppService`                | `CustomerAppService`    |
| domain/domain          | `Xxx` (聚合根)                    | `Customer`              |
| domain/service         | `XxxDomainService`             | `CustomerDomainService` |
| domain/gateway         | `XxxGateway` / `XxxRepository` | `CustomerRepository`    |
| infrastructure/manager | `XxxManager`                   | `CustomerManager`       |
| client/command         | `动词+名词+Cmd`                    | `AddCustomerCmd`        |
| client/event           | `名词+动词分词+Evt`                  | `CustomerAddedEvt`      |
| client/query           | `动词+名词+Qry`                    | `PageCustomerQry`       |

### 5.2 方法命名
- **格式**：动名词结构
- **示例**：`addCustomer`、`queryPage`、`handle`

### 5.3 字段命名
- **格式**：名词
- ✅ `billAcctCount`
- ❌ `countBillAcct`

---

## 六、关键约束

1. **Gateway只在domain层定义和使用**，同工程调用直接用DomainService/AppService
2. **client模块的Command/Query/Event尽量扁平化**，不作为DTO/值对象/实体复用
3. **分页返回统一使用** `org.springframework.data.domain.Page<T>`
4. **Result/PageResult仅出现在api/adapter层**
5. **领域服务与应用服务均无状态**，用户信息由adapter透传
