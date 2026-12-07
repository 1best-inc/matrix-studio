# 架构约束

## 模块→层→包映射

| 模块 | 层 | 包名 |
|------|-----|------|
| `${projectCode}-api` | API 层 | `${basePackage}.api` |
| `${projectCode}-client` | Client 层 | `${basePackage}.client.{command,query,event}` |
| `${projectCode}-domain` | Domain 层 | `${basePackage}.domain` |
| `${projectCode}-application` | Application 层 | `${basePackage}.service` |
| `${projectCode}-infrastructure` | Infrastructure 层 | `${basePackage}.gatewayimpl`, `${basePackage}.database` |

---

## 三模型隔离

| 模型 | 位置 | 说明 |
|------|------|------|
| **Domain 模型** | `${basePackage}.domain` | 聚合根、实体、值对象 |
| **Entity 模型** | `${basePackage}.database.entity` | 数据库实体 |
| **DTO 模型** | `${basePackage}.dto` / `${basePackage}.client` | 层间数据传输 |

**约束**：Domain 不依赖 Entity/DTO，Entity 只用于持久化，DTO 用于层间传输。

---

## Gateway 模式

- **Repository（内部数据）**：`DomainService → Repository → GatewayRepoImpl → EntityManager`
- **GatewayClient（外部服务）**：`DomainService → GatewayClient → GatewayClientImpl → RpcWrapper`

---

## 依赖注入规范

| 方式 | 状态 | 说明 |
|------|------|------|
| `@RequiredArgsConstructor` | ✅ 推荐 | 构造器注入 |
| `@Autowired` | ❌ 禁止 | 字段注入 |

---

## 事务管理

| 场景 | 处理方式 |
|------|----------|
| 跨聚合操作 | 使用 `@MultiTransactional` |
| 单聚合操作 | 无需事务注解 |

---

## 命名规范

### 类命名

| 类型 | 模式 | 示例 |
|------|------|------|
| 聚合根 | `{Name}` | `Order` |
| Command | `{Verb}{Name}Cmd` | `CreateOrderCmd` |
| Query | `{Verb}{Name}Qry` | `GetOrderQry` |
| Event | `{Name}{VerbPast}Evt` | `OrderCreatedEvt` |
| DomainService | `{Name}DomainService` | `OrderDomainService` |
| ApplicationService | `{Name}ApplicationService` | `OrderApplicationService` |
| Repository | `{Name}Repository` | `OrderRepository` |
| GatewayRepoImpl | `{Name}GatewayRepoImpl` | `OrderGatewayRepoImpl` |
| GatewayClient | `{Name}GatewayClient` | `SupplierGatewayClient` |
| EntityManager | `{Name}EntityManager` | `OrderEntityManager` |
| Convertor | `{Name}Convertor` | `OrderConvertor` |

---

## AVDL 注解速查

| 层级 | 注解 | 描述 |
|------|------|------|
| 类型 | `@DomainObject`, `@DomainService`, `@ApplicationService` | 领域/应用组件 |
| 类型 | `@Command`, `@Query`, `@DomainEvent` | DTO 类型 |
| 方法 | `@CommandHandler`, `@QueryHandler`, `@EventHandler`, `@Scheduler` | 处理器 |
| 字段 | `@DomainId`, `@DomainState`, `@DomainField` | 字段标识 |

---

## 项目骨架参数

| 参数 | 值 |
|------|------|
| Java | 21 |
| 构建 | Gradle 多模块 |
| 持久化 | tk.mybatis + MySQL |
| 缓存/锁 | Redis（`SimpleRedisLock`） |
| 序列化 | FastJson / Jackson |
| ID 生成 | `OrderDomain` 枚举 + `EasyGenerator` |
| MapStruct | 1.5.2.Final |
| Lombok | 1.18.20+ |

---

## 关键要点

1. **三模型隔离**：Domain、Entity、DTO 不混用
2. **Gateway 模式**：Repository 管内部，GatewayClient 管外部
3. **依赖注入**：使用 `@RequiredArgsConstructor`
4. **事务管理**：跨聚合标注 `@MultiTransactional`