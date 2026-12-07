# Matrix Framework - 分层规范

**分层表格**

| 层级名称 | 模块名 | 描述 | 包含文件类型 |
|---|---|---|---|
| AdapterBff | ${projectCode}-adapter-bff | BFF适配器层 | GRAPHQL_SCHEMA |
| AdapterBg | ${projectCode}-adapter-bg | 后台适配器层 | JOB_PROCESSOR, DOMAIN_EVENT_CONSUMER |
| Api | ${projectCode}-api | API层 |  |
| Client | ${projectCode}-client | 客户端层 | COMMAND, QUERY, DOMAIN_EVENT, ENUM, VALUE_OBJECT |
| Domain | ${projectCode}-domain | 领域层 | DOMAIN_OBJECT, DOMAIN_SERVICE, GATEWAY_CLIENT, GATEWAY_REPOSITORY |
| Application | ${projectCode}-application | 应用层 | APPLICATION_SERVICE |
| Infrastructure | ${projectCode}-infrastructure | 基础设施层 | DATABASE_ENTITY, DATABASE_MAPPER, GATEWAY_CLIENT_IMPL, GATEWAY_REPO_IMPL, ENTITY_MANAGER, ENTITY_MODEL, RPC_WRAPPER |

**文件类型表格**

| 类型 | 描述 | 模板引用 | 包模板 |
|---|---|---|---|
| DOMAIN_OBJECT | 领域对象 | DOMAIN_OBJECT | ${basePackage}.domain |
| DOMAIN_SERVICE | 领域服务 | DOMAIN_SERVICE | ${basePackage}.service |
| JOB_PROCESSOR | 定时任务处理器 | JOB_PROCESSOR | ${basePackage}.zss |
| DOMAIN_EVENT_CONSUMER | 领域事件消费者 | DOMAIN_EVENT_CONSUMER | ${basePackage}.consumer |
| ENUM | 枚举对象 | ENUM | ${basePackage}.constant |
| COMMAND | 命令对象 | COMMAND | ${basePackage}.command |
| QUERY | 查询对象 | QUERY | ${basePackage}.query |
| DOMAIN_EVENT | 领域事件 | DOMAIN_EVENT | ${basePackage}.event |
| VALUE_OBJECT | 值对象 | VALUE_OBJECT | ${basePackage}.domain |
| GATEWAY_CLIENT | 网关客户端接口 | GATEWAY_CLIENT | ${basePackage}.gateway.client |
| GATEWAY_REPOSITORY | 仓储接口 | GATEWAY_REPOSITORY | ${basePackage}.gateway.repository |
| APPLICATION_SERVICE | 应用服务 | APPLICATION_SERVICE | ${basePackage}.service |
| DATABASE_ENTITY | 数据库实体 | DATABASE_ENTITY | ${basePackage}.database.entity |
| DATABASE_MAPPER | 数据库映射器 | DATABASE_MAPPER | ${basePackage}.database.mapper |
| GATEWAY_CLIENT_IMPL | 网关客户端实现 | GATEWAY_CLIENT_IMPL | ${basePackage}.gatewayimpl.client |
| GATEWAY_REPO_IMPL | 仓储实现 | GATEWAY_REPO_IMPL | ${basePackage}.gatewayimpl.repository |
| ENTITY_MANAGER | 实体管理器 | ENTITY_MANAGER | ${basePackage}.manager |
| ENTITY_MODEL | 实体模型 | ENTITY_MODEL | ${basePackage}.model |
| CONVERTOR | 类型转换器 | CONVERTOR | ${basePackage}.convertor |
| RPC_WRAPPER | RPC 包装器 | - | - |
| GRAPHQL_SCHEMA | GraphQL Schema | GRAPHQL_SCHEMA | graphql |
