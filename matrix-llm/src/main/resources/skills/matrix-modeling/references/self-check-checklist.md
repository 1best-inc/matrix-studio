# AVDL 建模自检清单

> **在调用 `check_avdl` 之前逐条通过，每条必须为 ✅。** check_avdl 只做语法解析，以下语义规则不会被工具捕获。

## 一、文件组织

- [ ] 按领域拆分，一个 `.avdl` 文件只含一个领域
- [ ] 输出路径：`design/<Domain>.avdl`
- [ ] 文件内按类型 → DomainService → ApplicationService → BizCapacity 顺序排列

## 二、命名空间

- [ ] 类型协议命名空间以 `.domain` 结尾：`@namespace("com.example.<domain>.domain")`
- [ ] 服务协议命名空间以 `.service` 结尾：`@namespace("com.example.<domain>.service")`
- [ ] 业务能力命名空间以 `.capacity` 结尾：`@namespace("com.example.<domain>.capacity")`
- [ ] Command/Query/Event record 各自的子命名空间：`*.command` / `*.query` / `*.event`

## 三、协议分隔 `---`

- [ ] 每条 `---` 分隔符独占一行，前后无多余空格
- [ ] 类型、DomainService、ApplicationService、BizCapacity 各在独立的 `---` 分隔区块内
- [ ] 每个 `---` 之后的 protocol 有独立的 `@namespace`

## 四、领域对象（@DomainObject）

- [ ] 聚合根标注：`@DomainObject({"domain":"<Domain>", "type":"AGGREGATE_ROOT"})`
- [ ] 实体标注：`@DomainObject({"domain":"<Domain>", "type":"ENTITY_OBJECT"})`
- [ ] 值对象标注：`@DomainObject({"domain":"<Domain>", "type":"VALUE_OBJECT"})`
- [ ] ⚠️ 注解使用 map 语法 `{"key":"val", ...}`，不可用 `type=AGGREGATE_ROOT` 等键值语法
- [ ] 聚合根/实体 **必须且仅包含一个** `@DomainId` 字段
- [ ] 状态字段 **必须** 标注 `@DomainState`，类型引用状态枚举
- [ ] 持久化字段标注 `@DomainField`（仅领域对象，DTO 不加）
- [ ] `@DomainField` 不用于 Command/Query/Event record

## 五、状态枚举

- [ ] 聚合根的状态枚举以 `<Aggregate>Status` 命名（如 `OrderStatus`）
- [ ] 枚举值全部大写（含下划线分隔）：`CREATED`、`PAID`、`CANCELED`
- [ ] `@Transition` 的 `fromState` / `toState` 值引用此枚举的成员名

## 六、DomainService（@DomainService）

- [ ] 标注：`@DomainService({"domain":"<Domain>"})`
- [ ] 方法使用 `@CommandHandler` 或 `@DomainMethod` 或 `@Transition`
- [ ] ⚠️ 禁止在 DomainService 中使用 `@QueryHandler` 或 `@EventHandler`
- [ ] 方法的返回值是可解析的 record（同文件或同命名空间内可找到定义）
- [ ] 方法的参数类型（Command）的 record 定义在方法所在的 protocol 内或通过 namespace 引用

## 七、ApplicationService（@ApplicationService）

- [ ] 标注：`@ApplicationService({"domain":"<Domain>"})`
- [ ] 方法使用 `@QueryHandler` 或 `@CommandHandler` 或 `@EventHandler`
- [ ] ⚠️ `@QueryHandler` **仅**用于 ApplicationService，不可用于 DomainService
- [ ] `@EventHandler` 可用于 ApplicationService 或 DomainEventConsumer
- [ ] Query 返回类型可以是领域对象 record 或专用数据模型

## 八、消息定义（Command / Query / Event）

- [ ] Command record 标注 `@Command`，命名以 `Cmd` 结尾（如 `CreateOrderCmd`）
- [ ] Query record 标注 `@Query`，命名以 `Qry` 结尾（如 `PageOrderQry`）
- [ ] Event record 标注 `@DomainEvent`，命名以 `Evt` 结尾（如 `OrderCreatedEvt`）
- [ ] 消息 record 放在对应的子命名空间：`*.command` / `*.query` / `*.event`
- [ ] ⚠️ DTO（Command/Query/Event）record 不添加 `@DomainId`、`@DomainState`、`@DomainField`
- [ ] 消息 record 的字段类型是否在同文件或同命名空间内可解析

## 九、BizCapacityApi

- [ ] 标注：`@BizCapacityApi({"name":"<描述>"})`
- [ ] 协议命名：`<Domain>BizCapacity`
- [ ] 命名空间以 `.capacity` 结尾
- [ ] 查询方法标注 `@ApiQuery`，命令方法标注 `@ApiMutation`
- [ ] 委托方法用 `@ApiConnect({"target":"<ServiceName>.<method>"})` 声明
- [ ] ⚠️ 响应结构的 record 仅定义在 BizCapacity protocol 内，不复用领域 record
- [ ] ⚠️ 字段级 `@ApiConnect` 仅用于 BizCapacity 的响应 record 字段
- [ ] ⚠️ BizCapacity 方法不包含业务逻辑，只做委托声明
- [ ] 请求以 `Req` 结尾，响应以 `Resp` 结尾

## 十、注解语法一致性

- [ ] 多参数注解：使用 map 语法 `@Annotation({"key1":"val1", "key2":"val2"})`
- [ ] 单参数注解：可使用简单语法 `@Annotation("val")`
- [ ] ⚠️ 禁止键值对语法 `key=val`（如 `type=AGGREGATE_ROOT`）
- [ ] 方法级注解放在方法签名前一行
- [ ] 类级注解放在 `record` / `protocol` 关键词前一行
- [ ] 字段级注解放在字段声明前一行

## 十一、引用可解析性

- [ ] 方法签名引用的所有类型（参数、返回值）在同文件或同命名空间内可找到定义
- [ ] 跨 protocol 引用依赖同一 namespace
- [ ] `@ApiConnect` 的 `target` 指向的 service.method 在同文件 service protocol 中存在
