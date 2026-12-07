package io.matrix.parse.convert;

import com.fasterxml.jackson.databind.JsonNode;
import io.matrix.annotation.MatrixAnnotations;
import io.matrix.avro.AvroElement;
import io.matrix.avro.ElementKind;
import io.matrix.avro.Schema;
import io.matrix.model.*;
import io.matrix.model.code.CodeInfoSpec;
import io.matrix.model.code.CodeInformation;
import io.matrix.model.code.CodeSpecType;
import io.matrix.model.element.MdField;
import io.matrix.parse.ParsingContext;

import java.util.*;

/**
 * Avro Schema Field 解析规则
 * 负责将 Avro Schema.Field 转换为 MdField 对象
 */
public class FieldRule extends BaseParsingRule<MdField> {

    public FieldRule() {
        super(MatrixAnnotations.FIELD_ANNOTATIONS);
    }

    @Override
    public boolean match(ParsingContext context) {
        return context != null && context.getKind() == ElementKind.FIELD;
    }

    @Override
    public MdField parse(ParsingContext context) {
        Schema.Field field = context.getElement();
        if (field == null) {
            return null;
        }
        
        MdField mdField = new MdField();

        parseAnnotation(field.schema(), mdField);

        // 设置基本属性
        mdField.setName(field.name());
        mdField.setDisplayName(field.name());
        
        // 设置描述信息
        String doc = field.doc();
        if (doc != null && !doc.trim().isEmpty()) {
            mdField.setDescription(doc.trim());
        }
        
        // 设置类型信息
        MdTypeInfo typeInfo = createTypeInfoFromSchema(field.schema());
        mdField.setTypeInfo(typeInfo);
        
        // 处理必填属性 - 检查字段是否有默认值
        mdField.setRequired(!field.hasDefaultValue());
        mdField.setInherited(false);
        
        return mdField;
    }

    @Override
    protected void parseAnnotation(AvroElement element, MdAnnotator annotator) {
        if (element == null || annotator == null) {
            return;
        }
        Map<String, List<JsonNode>> allProps = element.getAllProps();
        if (allProps != null) {
            // 创建新的Map来避免类型问题
            Map<String, List<?>> safeProps = new HashMap<>(allProps);
            // TODO 先写死，不知为什么拿字段注解时把对应类型的注解也拿出来了
            safeProps.remove("DomainObject");
            annotator.setAllProps(safeProps);
        }
    }

    /**
     * 从 Avro Schema 创建 MdTypeInfo
     */
    private MdTypeInfo createTypeInfoFromSchema(Schema schema) {
        if (schema == null) {
            return createPrimitiveTypeInfo("java.lang.Object", MdType.OBJECT);
        }
        
        switch (schema.getType()) {
            case STRING:
                return createPrimitiveTypeInfo("java.lang.String", MdType.STRING);
            case INT:
                return createPrimitiveTypeInfo("java.lang.Integer", MdType.INTEGER);
            case LONG:
                return createPrimitiveTypeInfo("java.lang.Long", MdType.LONG);
            case FLOAT:
                return createPrimitiveTypeInfo("java.lang.Float", MdType.FLOAT);
            case DOUBLE:
                return createPrimitiveTypeInfo("java.lang.Double", MdType.DOUBLE);
            case BOOLEAN:
                return createPrimitiveTypeInfo("java.lang.Boolean", MdType.BOOLEAN);
            case ARRAY:
                return createArrayTypeInfo(schema.getElementType());
            case MAP:
                return createMapTypeInfo(schema.getValueType());
            case RECORD:
            case ENUM:
            case FIXED:
                return createNamedTypeInfo(schema);
            default:
                return createPrimitiveTypeInfo("java.lang.Object", MdType.OBJECT);
        }
    }

    /**
     * 创建基本类型的 MdTypeInfo
     */
    private MdTypeInfo createPrimitiveTypeInfo(String canonicalName, MdType mdType) {
        MdTypeInfo typeInfo = new MdTypeInfo();
        typeInfo.setType(mdType);
        typeInfo.setPrimitive(mdType.getGroup() == MdTypeGroup.PRIMITIVE);
        typeInfo.setPresentableText(getSimpleTypeName(canonicalName));
        
        // 设置代码信息
        CodeInfoSpec spec = new CodeInfoSpec(canonicalName, CodeSpecType.TYPE);
        spec.setCanonicalText(canonicalName);
        spec.setPresentableText(getSimpleTypeName(canonicalName));
        typeInfo.setCodeInformation(new CodeInformation(spec));
        
        return typeInfo;
    }

    /**
     * 创建数组类型的 MdTypeInfo
     */
    private MdTypeInfo createArrayTypeInfo(Schema elementSchema) {
        MdTypeInfo typeInfo = new MdTypeInfo();
        typeInfo.setType(MdType.LIST);
        typeInfo.setCollectable(true);
        typeInfo.setPrimitive(false);
        
        // 设置元素类型
        MdTypeInfo elementTypeInfo = createTypeInfoFromSchema(elementSchema);
        typeInfo.setItemTypes(Collections.singletonList(elementTypeInfo));
        
        String elementTypeName = elementTypeInfo.getPresentableText();
        String presentableText = "List<" + elementTypeName + ">";
        typeInfo.setPresentableText(presentableText);
        
        // 设置代码信息
        CodeInfoSpec spec = new CodeInfoSpec("java.util.List", CodeSpecType.TYPE);
        spec.setCanonicalText("java.util.List<" + getCanonicalText(elementTypeInfo) + ">");
        spec.setPresentableText(presentableText);
        spec.setInterface(true);
        typeInfo.setCodeInformation(new CodeInformation(spec));
        
        return typeInfo;
    }

    /**
     * 创建Map类型的 MdTypeInfo
     */
    private MdTypeInfo createMapTypeInfo(Schema valueSchema) {
        MdTypeInfo typeInfo = new MdTypeInfo();
        typeInfo.setType(MdType.MAP);
        typeInfo.setCollectable(true);
        typeInfo.setPrimitive(false);
        
        // Map的key总是String类型，value是指定的类型
        MdTypeInfo keyTypeInfo = createPrimitiveTypeInfo("java.lang.String", MdType.STRING);
        MdTypeInfo valueTypeInfo = createTypeInfoFromSchema(valueSchema);
        typeInfo.setItemTypes(Arrays.asList(keyTypeInfo, valueTypeInfo));
        
        String presentableText = "Map<String, " + valueTypeInfo.getPresentableText() + ">";
        typeInfo.setPresentableText(presentableText);
        
        // 设置代码信息
        CodeInfoSpec spec = new CodeInfoSpec("java.util.Map", CodeSpecType.TYPE);
        spec.setCanonicalText("java.util.Map<java.lang.String, " + getCanonicalText(valueTypeInfo) + ">");
        spec.setPresentableText(presentableText);
        spec.setInterface(true);
        typeInfo.setCodeInformation(new CodeInformation(spec));
        
        return typeInfo;
    }

    /**
     * 创建命名类型的 MdTypeInfo (Record, Enum, Fixed)
     */
    private MdTypeInfo createNamedTypeInfo(Schema schema) {
        MdTypeInfo typeInfo = new MdTypeInfo();
        
        String name = schema.getName();
        String namespace = schema.getNamespace();
        String fullName = namespace != null ? namespace + "." + name : name;
        
        // 根据Schema类型设置MdType
        MdType mdType = schema.getType() == Schema.Type.ENUM ? MdType.ENUM : MdType.STRUCTURE_OBJECT;
        
        typeInfo.setType(mdType);
        typeInfo.setPrimitive(false);
        typeInfo.setPresentableText(name);
        
        // 设置对象名称引用
        MdReference objectName = new MdReference();
        objectName.setName(name);
        objectName.setNamespace(namespace);
        typeInfo.setObjectName(objectName);
        
        // 设置代码信息
        CodeInfoSpec spec = new CodeInfoSpec(fullName, CodeSpecType.TYPE);
        spec.setCanonicalText(fullName);
        spec.setPresentableText(name);
        spec.setName(name);
        if (namespace != null) {
            spec.setPkg(namespace);
        }
        spec.setEnum(schema.getType() == Schema.Type.ENUM);
        typeInfo.setCodeInformation(new CodeInformation(spec));
        
        return typeInfo;
    }

    /**
     * 获取类型的简单名称
     */
    private String getSimpleTypeName(String canonicalName) {
        if (canonicalName == null) {
            return "Object";
        }
        int lastDot = canonicalName.lastIndexOf('.');
        return lastDot >= 0 ? canonicalName.substring(lastDot + 1) : canonicalName;
    }

    /**
     * 获取类型的规范文本
     */
    private String getCanonicalText(MdTypeInfo typeInfo) {
        if (typeInfo == null || typeInfo.getCodeInformation() == null) {
            return "java.lang.Object";
        }
        CodeInfoSpec spec = typeInfo.getCodeInformation().getSpec();
        return spec != null ? spec.getCanonicalText() : "java.lang.Object";
    }
}
