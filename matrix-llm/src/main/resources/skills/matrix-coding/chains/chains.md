# 代码链开发指南

## 核心资料

### 1. 场景定义

| 场景 | 描述 | 识别特征 |
|------|------|----------|
| **单聚合写** | 单一聚合根的业务操作 | DomainService 中的 CommandHandler |
| **多聚合写** | 多个聚合协作的业务流程 | AppService 中的 CommandHandler |
| **查询** | CQRS 查询端数据查询 | AppService 中的 QueryHandler |
| **后台任务** | 定时任务或事件消费 | JobProcessor 或 EventConsumer |

> **注意**：DomainService 中的查询方法不标记 QueryHandler，不给接入层提供能力，只给 DomainService 内部使用

### 2. 代码生成矩阵

| 层级 | 文件类型 | 单聚合写 | 多聚合写 | 查询 | 后台任务 | 开发文档 |
|------|----------|----------|----------|------|----------|----------|
| **adapter-bff** | `graphql-schema` | ⚡ | ⚡ | ⚡ | ❌ | - |
| **adapter-bff** | `convertor` | ⚡ | ⚡ | ⚡ | ❌ | - |
| **adapter-bg** | `job-processor` | ❌ | ❌ | ❌ | ✅ | `components/job-processor.md` |
| **adapter-bg** | `domain-event-consumer` | ❌ | ❌ | ❌ | ✅ | `components/domain-event-consumer.md` |
| **adapter-bg** | `convertor` | ⚡ | ⚡ | ⚡ | ⚡ | - |
| **client** | `command` | ✅ | ✅ | ❌ | ⚡ | - |
| **client** | `query` | ❌ | ❌ | ✅ | ⚡ | - |
| **client** | `domain-event` | ⚡ | ⚡ | ❌ | ⚡ | - |
| **client** | `enum-object` | ⚡ | ⚡ | ⚡ | ⚡ | - |
| **application** | `application-service` | ❌ | ✅ | ✅ | ✅ | `components/application-service.md` |
| **application** | `convertor` | ❌ | ✅ | ✅ | ✅ | `components/convertor.md` |
| **domain** | `domain-object` | ✅ | ✅ | ❌ | ✅ | `components/domain-object.md` |
| **domain** | `domain-service` | ✅ | ✅ | ❌ | ✅ | `components/domain-service.md` |
| **domain** | `gateway-client` | ⚡ | ⚡ | ❌ | ⚡ | `components/gateway-client.md` |
| **domain** | `gateway-repository` | ✅ | ✅ | ❌ | ✅ | - |
| **domain** | `convertor` | ✅ | ✅ | ❌ | ✅ | `components/convertor.md` |
| **infrastructure** | `database-entity` | ✅ | ✅ | ✅ | ✅ | `components/entity.md` |
| **infrastructure** | `database-mapper` | ✅ | ✅ | ✅ | ✅ | `components/mapper.md` |
| **infrastructure** | `entity-manager` | ✅ | ✅ | ✅ | ✅ | `specs/repository-support.md`, `components/entity-manager.md` |
| **infrastructure** | `gateway-repo-impl` | ✅ | ✅ | ❌ | ✅ | `components/gateway-repo-impl.md` |
| **infrastructure** | `gateway-client-impl` | ⚡ | ⚡ | ❌ | ⚡ | `components/gateway-client-impl.md` |
| **infrastructure** | `rpc-wrapper` | ⚡ | ⚡ | ❌ | ⚡ | `components/rpc-wrapper.md` |
| **infrastructure** | `entity-model` | ⚡ | ⚡ | ⚡ | ⚡ | - |
| **infrastructure** | `convertor` | ✅ | ✅ | ✅ | ✅ | - |

**标记说明**：✅ 必须实现 | ⚡ 按需实现 | ❌ 无需实现

### 3. 关键原则

1. **编排层级清晰**：application-service 编排 domain-service，domain-service 编排 domain-object、 gateway-client、 repository
2. **CQRS 分离**：写操作经过 domain-service，查询直接查 entity-manager
3. **文档驱动**：代码实现必须遵循参考文档

### 4. 详细资源

- **组件规范**：`components/` 目录下的各 `.md` 文件
- **仓储规范**：`specs/repository-support.md`

---

## 使用方式

### 场景判定
根据方法特征判定场景类型（单聚合写/多聚合写/查询/后台任务）

### 组件检索
在代码生成矩阵中找到对应场景列，筛选标记为 ✅（必须实现）和 ⚡（按需实现）的行，获取：
- 层级位置
- 文件类型
- 开发文档路径

### 实现顺序
按照层级顺序 `adapter → client → application → domain → infrastructure` 实现代码