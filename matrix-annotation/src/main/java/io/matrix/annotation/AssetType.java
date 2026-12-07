package io.matrix.annotation;

public interface AssetType {
    // 请求对象
    String REQUEST = "REQUEST";
    // 数据传输对象
    String DTO = "DTO";
    // 命令对象
    String COMMAND = "COMMAND";
    // 查询对象
    String QUERY = "QUERY";
    // 值对象
    String VALUE_OBJECT = "VALUE_OBJECT";
    // 领域事件
    String DOMAIN_EVENT = "DOMAIN_EVENT";
    // 领域对象
    String DOMAIN_OBJECT = "DOMAIN_OBJECT";
    // 数据模型
    String DATA_MODEL = "DATA_MODEL";
    // 实体模型
    String ENTITY_MODEL = "ENTITY_MODEL";
    // 业务能力接口
    String BIZ_CAPACITY_API = "BIZ_CAPACITY_API";
    // 业务能力服务
    String BIZ_CAPACITY_CONTROLLER = "BIZ_CAPACITY_CONTROLLER";
    // 业务能力服务
    String BIZ_CAPACITY_DUBBO = "BIZ_CAPACITY_DUBBO";
    // 应用服务
    String APPLICATION_SERVICE = "APPLICATION_SERVICE";
    // 领域服务
    String DOMAIN_SERVICE = "DOMAIN_SERVICE";
    // 事件消费者
    String DOMAIN_EVENT_CONSUMER = "DOMAIN_EVENT_CONSUMER";
    // 定时任务处理器
    String JOB_PROCESSOR = "JOB_PROCESSOR";
    // 转换器
    String CONVERTOR = "CONVERTOR";
    // 枚举
    String ENUM = "ENUM";
    // 网关客户端接口
    String GATEWAY_CLIENT = "GATEWAY_CLIENT";
    // 仓储接口
    String GATEWAY_REPOSITORY = "GATEWAY_REPOSITORY";
    // 数据库实体
    String DATABASE_ENTITY = "DATABASE_ENTITY";
    // MyBatis Mapper
    String DATABASE_MAPPER = "DATABASE_MAPPER";
    // 网关客户端实现
    String GATEWAY_CLIENT_IMPL = "GATEWAY_CLIENT_IMPL";
    // 仓储实现
    String GATEWAY_REPO_IMPL = "GATEWAY_REPO_IMPL";
    // 实体管理器
    String ENTITY_MANAGER = "ENTITY_MANAGER";
    // RPC包装器
    String RPC_WRAPPER = "RPC_WRAPPER";
    // 扩展点
    String EXTENSION_POINT = "EXTENSION_POINT";
    // 扩展实现
    String EXTENSION = "EXTENSION";
    // GraphQL Schema
    String GRAPHQL_SCHEMA = "GRAPHQL_SCHEMA";
    // 未知
    String UNKNOWN = "UNKNOWN";
}
