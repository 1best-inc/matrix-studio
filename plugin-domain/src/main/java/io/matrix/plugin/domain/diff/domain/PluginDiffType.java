package io.matrix.plugin.domain.diff.domain;

public enum PluginDiffType {
    ELEMENT_DOMAIN("MODULE_CENTER", "限界上下文", true),
    ELEMENT_BUSINESS_CAPABILITY("biz-capacity-service", "商业能力", true),
    ELEMENT_APP("APP", "应用", true),
    ELEMENT_DOMAIN_OBJECT("domain-object", "领域对象", true),
    ELEMENT_DOMAIN_EVENT("domain-event", "领域事件", true),
    ELEMENT_DOMAIN_EVENT_CONSUMER("domain-event-consumer", "领域事件消费者", true),
    ELEMENT_DOMAIN_SERVICE("domain-service", "领域服务", true),
    ELEMENT_DATA_MODEL("data-model", "数据模型", true),
    ELEMENT_MODEL_MAPPING("model-mapping", "模型映射", true),
    ELEMENT_DEFAULT_DATA_MODEL("default-data-model", "", true),
    ELEMENT_DIAGRAM("domain-diagram", "", true),
    ELEMENT_APPLICATION_SERVICE("application-service", "应用服务", true),
    ELEMENT_EXTENSION_POINT("extension-point", "扩展点", true),
    ELEMENT_STRUCTURE_OBJECT("structure-object", "结构对象", true),
    ELEMENT_CUSTOM_OBJECT("custom-object", "自定义类型", true),
    ELEMENT_FIELD("field", "属性", true),
    ELEMENT_BUSINESS_CAPABILITY_API("biz-capacity-api", "商业能力", true),
    ELEMENT_RELATIONSHIP("relationship", "对象关系", true),
    ELEMENT_METHOD("method", "服务操作", true),
    ELEMENT_OPERATION("operation", "服务操作", true),
    ELEMENT_METHOD_PARAM_OUTPUT("output-method-parameter", "出参", true),
    ELEMENT_METHOD_PARAM_INPUT("input-method-parameter", "入参", true),
    EXTENSION_POINT_REF("extension_point_ref", "扩展点信息", true),
    ELEMENT_BASE_CONSTRAINT("base-constraint", "", true),
    ELEMENT_ITEM("item", "", true),
    ELEMENT_API_OPERATION("biz-capacity-api-operation", "商业能力服务操作", true),
    ELEMENT_DEPENDENCIES("dependencies", "依赖", true),
    ELEMENT_EVENT_REFERENCE_STR("event-reference-str", "消费者引用的对象参数", true),
    ELEMENT_EVENT_REFERENCE_STR_NAME("event-reference-str-name", "消费者引用的对象参数", false),
    ELEMENT_EVENT_REFERENCE_STR_DISPLAY_NAME("event-reference-str-display-name", "消费者引用的对象参数", false),
    ELEMENT_EVENT_REFERENCE_STR_NAMESPACE("event-reference-str-namespace", "消费者引用的对象参数", false),
    ELEMENT_EVENT_REFERENCE_EVENT("event-reference-event", "消费者引用的领域事件", true),
    ATTRIBUTE_DISPLAYNAME("displayName", "名称", true),
    ATTRIBUTE_DESCRIPTION("description", "描述", true),
    ATTRIBUTE_OBJECTTYPE("objectType", "对象类型", true),
    ATTRIBUTE_ROOT("root", "聚合根", true),
    ATTRIBUTE_EXTENDSOBJECT("extendsObject", "继承父对象", true),
    ATTRIBUTE_RELATEDOBJECT("relatedObject", "目标对象编码", true),
    ATTRIBUTE_RELATEDOBJECT_NAME("relatedObjectName", "目标对象名称", true),
    ATTRIBUTE_RELATIONTYPE("relationType", "关系类型", true),
    ATTRIBUTE_MULTIPLICITY("multiplicity", "关系重数", true),
    ATTRIBUTE_RELATION_FIELD("relationField", "字段编码", true),
    ATTRIBUTE_RELATION_FIELD_NAME("relationFieldName", "字段名称", true),
    ATTRIBUTE_REQUIRED("required", "必填", true),
    ATTRIBUTE_TYPEINFO("typeInfo", "类型", true),
    ATTRIBUTE_TABLE_NAME("tableName", "表名", true),
    ATTRIBUTE_MARSHALL_NAME("marshalName", "表字段名", true),
    ATTRIBUTE_IS_REQUIRED("strObjIsRequired", "字段必填", true),
    ATTRIBUTE_CODEINFOMATION_STRING("codeInformationString", "代码实现", true),
    ATTRIBUTE_CODEINFOMATION("codeInformation", "代码实现", false),
    ATTRIBUTE_CODE_INFO_VERSION("version", "", false),
    ATTRIBUTE_CODE_SPEC_QUALIFIED_NAME("qualifiedName", "代码实现", false),
    ATTRIBUTE_CODE_SPEC_TYPE("type", "", false),
    ATTRIBUTE_CODE_SPEC_CANONICAL_TEXT("canonicalText", "", false),
    ATTRIBUTE_CODE_SPEC_IS_PRIMITIVE("isPrimitive", "", false),
    ATTRIBUTE_CODE_SPEC_IS_INTERFACE("isInterface", "", false),
    ATTRIBUTE_CODE_SPEC_IS_ENUM("isEnum", "", false),
    ATTRIBUTE_CODE_SPEC_IS_ANNOTATION_TYPE("isAnnotationType", "", false),
    ATTRIBUTE_CODE_SPEC_IS_ARRAY("isArray", "", false),
    ATTRIBUTE_CODE_SPEC_IS_ABSTRACT("isAbstract", "", false),
    ATTRIBUTE_CODE_SPEC_IS_TYPE_VAR("isTypeVar", "", false),
    ATTRIBUTE_CODE_SPEC_IS_WILDCARD("isWildcard", "", false),
    ATTRIBUTE_CODE_SPEC_IS_SUPER("isSuper", "", false),
    ATTRIBUTE_CODE_SPEC_IS_EXTENDS("isExtends", "", false),
    ATTRIBUTE_CODE_SPEC_BOUND("bound", "", false),
    ATTRIBUTE_CODE_SPEC_PKG("pkg", "", false),
    ATTRIBUTE_CODE_SPEC_NAME("name", "", false),
    ATTRIBUTE_CODE_SPEC_LAST_OPT_CLIENT("lastOptClient", "", false),
    ATTRIBUTE_CODE_SPEC_IS_FAKE("isFake", "", false),
    ATTRIBUTE_CODE_SPEC_IS_TYPE_PARAM("isTypeParam", "", false),
    ATTRIBUTE_CODE_SPEC_IS_PARAM_REPLACE("isParamReplace", "", false),
    ATTRIBUTE_CODE_SPEC_REAL_FQN("realFqn", "", false),
    ATTRIBUTE_CODE_SPEC_IS_WRITABLE("isWritable", "", false),
    ATTRIBUTE_CODE_SPEC_CONTAINING_CLASS_FQN("containingClassFqn", "", false),
    ATTRIBUTE_CODE_SPEC_IS_INNER("isInner", "", false),
    ATTRIBUTE_CODE_SPEC_COMPONENT_TYPE("componentType", "", false),
    ATTRIBUTE_CODE_SPEC_DEEP_COMPONENT_TYPE("deepComponentType", "", false),
    ATTRIBUTE_CODE_SPEC_DEEP_COMPONENT_NAME("deepComponentName", "", false),
    ATTRIBUTE_CODE_SPEC_PRESENTABLE_TEXT("presentableText", "", false),
    ATTRIBUTE_CODE_SPEC_ENUM_CONSTANTS("enumConstants", "", false),
    ENUM_CONSTANTS_NAME("enumName", "", false),
    ENUM_CONSTANTS_DESC("enumDesc", "", false),
    ENUM_CONSTANTS_ORDINAL("enumOrdinal", "", false),
    ENUM_CONSTANTS_VALUE("enumValue", "", false);

    public String code;
    public String value;
    public boolean isDisplay;

    private PluginDiffType(String code, String value, boolean isDisplay) {
        this.code = code;
        this.value = value;
        this.isDisplay = isDisplay;
    }

    public String getValue() {
        return this.value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getCode() {
        return this.code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public boolean isDisplay() {
        return this.isDisplay;
    }

    public static String getValueByCode(String code) {
        PluginDiffType[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            PluginDiffType platformFree = var1[var3];
            if (code.equals(platformFree.getCode())) {
                return platformFree.getValue();
            }
        }

        return null;
    }

    public static PluginDiffType getByCode(String code) {
        PluginDiffType[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            PluginDiffType platformFree = var1[var3];
            if (code.equals(platformFree.getCode())) {
                return platformFree;
            }
        }

        return null;
    }
}
