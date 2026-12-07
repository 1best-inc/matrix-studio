# Matrix 架构规范（建模版）

## 核心原则
- CQRS：读写分离；Command 驱动领域模型变更，Query 直查数据模型
- DDD：业务规则集中在领域层；应用层负责用例编排
- 依赖倒置：领域层只定义抽象（Gateway/Repository），实现属于基础设施层

## 三类模型
| 模型 | 建模目标（AVDL） | 典型承载 |
|---|---|---|
| Domain Model | 聚合根/实体/值对象与状态机、不变式 | @DomainObject（AGGREGATE_ROOT/ENTITY_OBJECT/VALUE_OBJECT）+ enum |
| Message Model | 用例输入输出（命令/查询/事件） | @Command / @Query / @DomainEvent record |
| Persistence/Read Model | 查询投影、存储实体 | 不在本技能建模范围内（如需可用 @CompileUnit 标注数据模型） |

## 分层职责（对建模的约束）
- Adapter：协议适配与用户态，不进入领域建模（对应接口/消息触发点即可）
- Application：用例编排与查询入口；建模为 @ApplicationService 的方法与消息
- Domain：业务规则与聚合生命周期；建模为 @DomainService 与领域对象
- Infrastructure：数据访问与外部集成实现，不在本技能建模范围内（如需仅表达“依赖抽象”）

## CQRS 建模落点
- Command（写）：以 Command record + @CommandHandler 表达写用例；领域服务负责校验、状态转换、产生事件
- Query（读）：以 Query record + @QueryHandler 表达查询用例；返回可用领域对象或专用数据模型（建议使用 @CompileUnit(DATA_MODEL)）
- Event（异步）：以 DomainEvent record + @EventHandler 表达事件输入/输出；事件应可幂等、可重放

## 关键约束
- 领域服务与应用服务均无状态；用户信息与权限上下文属于 Adapter，作为字段透传到命令/查询中
- 不在领域对象中混入外部系统的技术字段；跨系统用引用对象（如 Ref/Id）表达依赖
- 聚合边界优先服务一致性：同一事务内强一致的对象放同一聚合，跨聚合以事件/异步协作
