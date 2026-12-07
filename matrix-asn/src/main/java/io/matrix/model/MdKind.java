package io.matrix.model;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
public enum MdKind {
    DOMAIN("module-center", MdKindGroup.MODULE, "业务领域"),
    BIZ_CAPACITY_SERVICE("biz-capacity-service", MdKindGroup.MODULE, "业务能力服务"),
    APP("application", MdKindGroup.MODULE, "应用"),
    BUSINESS_PROCESS("business-process", MdKindGroup.MODULE, "业务流程"),
    CITIZEN_DOMAIN("citizen-domain", MdKindGroup.MODULE, "公民领域"),
    PACKAGE("package", MdKindGroup.FILE, "包"),
    FQN("fqn", MdKindGroup.FILE, "全限定名"),
    DOMAIN_SERVICE("domain-service", MdKindGroup.FILE, "领域服务"),
    DOMAIN_OBJECT("domain-object", MdKindGroup.FILE, "领域对象"),
    APPLICATION_SERVICE("application-service", MdKindGroup.FILE, "应用服务"),
    CONSTANT_OBJECT("constant-object", MdKindGroup.FILE, "枚举对象"),
    STRUCTURE_OBJECT("structure-object", MdKindGroup.FILE, "结构对象"),
    COMPILE_UNIT("compile-unit", MdKindGroup.FILE, "编译单元"),
    ENUM_OBJECT("enum-object", MdKindGroup.FILE, "枚举对象"),
    CUSTOM_OBJECT("custom-object", MdKindGroup.FILE, "自定义对象"),
    BIZ_CAPACITY_API("biz-capacity-api", MdKindGroup.FILE, "业务能力API"),
    MODEL_MAPPING("model-mapping", MdKindGroup.FILE, "模型映射"),
    DOMAIN_EVENT("domain-event", MdKindGroup.FILE, "领域事件"),
    DOMAIN_EVENT_CONSUMER("domain-event-consumer", MdKindGroup.FILE, "领域事件消费"),
    DATA_MODEL("data-model", MdKindGroup.FILE, "数据模型"),
    DIAGRAM("domain-diagram", MdKindGroup.FILE, "领域图"),
    EXTENSION_POINT("extension-point", MdKindGroup.FILE, "扩展点"),
    RELATIONSHIP("relationship", MdKindGroup.ELEMENT, "关系"),
    FIELD("field", MdKindGroup.ELEMENT, "字段"),
    DATA_FIELD("data-field", MdKindGroup.ELEMENT, "数据字段"),
    METHOD("method", MdKindGroup.ELEMENT, "方法"),
    OPERATION("operation", MdKindGroup.ELEMENT, "操作"),
    API_OPERATION("api-operation", MdKindGroup.ELEMENT, "API操作"),
    BUSINESS_OPERATION("business-operation", MdKindGroup.ELEMENT, "业务操作"),
    FIELD_MAPPING("field-mapping", MdKindGroup.ELEMENT, "字段映射"),
    METHOD_PARAM_OUTPUT("output-method-parameter", MdKindGroup.ELEMENT, "输出参数"),
    METHOD_PARAM_INPUT("input-method-parameter", MdKindGroup.ELEMENT, "输入参数"),
    BASE_CONSTRAINT("base-constraint", MdKindGroup.ELEMENT, "基础约束"),
    JOB_PROCESSOR("job-processor", MdKindGroup.FILE, "任务处理器"),
    BLUEPRINT("blueprint", MdKindGroup.ARCHETYPE, "蓝图"),
    ARCHETYPE("archetype", MdKindGroup.ARCHETYPE, "架构原型"),
    ARCH_INIT("init", MdKindGroup.ARCHETYPE, "初始化"),
    ARCH_LAYER("layer", MdKindGroup.ARCHETYPE, "层"),
    ARCH_ACTION("action", MdKindGroup.ARCHETYPE, "操作"),
    ARCH_ASSET("asset", MdKindGroup.ARCHETYPE, "资产"),
    ARCH_SCHEMA("schema", MdKindGroup.ARCHETYPE, "操作"),
    ARCH_TEMPLATE("template", MdKindGroup.ARCHETYPE, "模板"),
    ARCH_BOUNDED_CONTEXT("bounded-context", MdKindGroup.ARCHETYPE, "限界上下文"),
    ARCH_CONTEXT_MAP("context-map", MdKindGroup.ARCHETYPE, "上下文映射"),
    FRONTEND("frontend", MdKindGroup.FRONTEND, "前端原型"),
    UI_COMPONENT("ui-component", MdKindGroup.FRONTEND, "前端组件"),
    UI_PAGE("ui-page", MdKindGroup.FRONTEND, "前端页面"),
    UNKNOWN("unknown", MdKindGroup.UNKNOWN, "未知"),;

    private final String code;
    private final MdKindGroup group;
    private final String displayName;

    MdKind(String code, MdKindGroup group, String displayName) {
        this.code = code;
        this.group = group;
        this.displayName = displayName;
    }

    public final String getCode() {
        return this.code;
    }

    public boolean isService() {
        return this.group == MdKindGroup.SERVICE;
    }

    public boolean isDto() {
        return this.group == MdKindGroup.DTO;
    }

    public final MdKindGroup getGroup() {
        return this.group;
    }

    public final String getDisplayName() {
        return this.displayName;
    }

    public static int compare(MdKind kind1, MdKind kind2) {
        return kind1.getCode().compareTo(kind2.getCode());
    }
}
