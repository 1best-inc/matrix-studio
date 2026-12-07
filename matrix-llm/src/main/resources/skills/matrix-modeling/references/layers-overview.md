# Matrix 分层规范（建模版）

## 分层与资产类型映射
| 层 | 关注点 | AVDL 产出（核心） |
|---|---|---|
| Client（可选） | 跨模块共享消息定义 | COMMAND, QUERY, DOMAIN_EVENT, ENUM, VALUE_OBJECT |
| Domain | 领域模型与写侧规则 | DOMAIN_OBJECT, DOMAIN_SERVICE, GATEWAY_*（仅定义抽象） |
| Application | 用例编排与读侧入口 | APPLICATION_SERVICE |
| Infrastructure | 数据访问与外部集成实现 | 不在本技能建模范围内（仅在需要时用抽象表达依赖） |
| Adapter | 协议适配（API/MQ/Job） | 不在本技能建模范围内（仅体现触发方式与入口方法） |

## 建模输出建议
- 单领域单文件：`design/<Domain>.avdl`
- 文件内结构：
  - 类型区：领域对象（@DomainObject）、状态枚举（enum）、必要的值对象
  - `---`
  - 领域服务区：@DomainService + Command/DomainMethod/Transition
  - `---`
  - 应用服务区：@ApplicationService + QueryHandler/EventHandler/用例编排入口

## 服务职责边界（速查）
- @DomainService
  - 管理聚合加载与变更、状态转换、规则校验、产生领域事件
  - 方法以 @CommandHandler/@DomainMethod/@Transition 表达
- @ApplicationService
  - 编排多个领域服务或跨聚合流程；提供查询入口；消费事件进行流程推进
  - 方法以 @CommandHandler/@QueryHandler/@EventHandler 表达

## Query 结果建模
- 简单查询可直接返回领域对象
- 复杂报表/统计建议返回专用数据模型：@CompileUnit(type="DATA_MODEL") 或独立 record（并标注用途）
