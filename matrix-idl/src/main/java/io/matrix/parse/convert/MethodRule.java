package io.matrix.parse.convert;

import io.matrix.annotation.MatrixAnnotations;
import io.matrix.avro.Protocol;
import io.matrix.avro.Schema;
import io.matrix.model.*;
import io.matrix.model.code.CodeInfoSpec;
import io.matrix.model.code.CodeInformation;
import io.matrix.model.code.CodeSpecType;
import io.matrix.model.element.MdInput;
import io.matrix.model.element.MdMethod;
import io.matrix.model.element.MdOutput;
import io.matrix.parse.ParsingContext;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Avro Protocol Message 解析规则
 * 负责将 Avro Protocol.Message 转换为 MdMethod 对象
 */
public class MethodRule extends BaseParsingRule<MdMethod> {

    public MethodRule() {
        super(MatrixAnnotations.MESSAGE_ANNOTATIONS);
    }

    @Override
    public MdMethod parse(ParsingContext context) {
        Protocol.Message message = context.getElement();
        if (message == null) {
            return null;
        }

        MdMethod method = new MdMethod();
        // 解析注解
        parseAnnotation(message, method);
        // 设置方法基本信息
        method.setName(message.getName());
        method.setDisplayName(message.getName());
        method.setDescription(message.getDoc());
        method.setInherited(false);
        
        // 解析输入参数
        List<MdInput> inputs = parseInputs(message.getRequest());
        method.setInputs(inputs);
        
        // 解析输出参数
        MdOutput output = parseOutput(message);
        method.setOutput(output);
        
        return method;
    }
    
    /**
     * 解析输入参数
     */
    private List<MdInput> parseInputs(Schema requestSchema) {
        List<MdInput> inputs = new ArrayList<>();
        
        if (requestSchema != null && requestSchema.getType() == Schema.Type.RECORD) {
            for (Schema.Field field : requestSchema.getFields()) {
                MdInput input = new MdInput();
                input.setName(field.name());
                input.setDisplayName(field.name());
                input.setDescription(field.doc());
                input.setRequired(!isOptional(field.schema()));
                input.setTypeInfo(createTypeInfoFromSchema(field.schema()));
                
                inputs.add(input);
            }
        }
        
        return inputs;
    }
    
    /**
     * 解析输出参数
     */
    private MdOutput parseOutput(Protocol.Message message) {
        MdOutput output = new MdOutput();
        
        if (message.isOneWay()) {
            // 单向消息返回 void
            output.setTypeInfo(createVoidTypeInfo());
        } else {
            // 双向消息返回响应类型
            Schema responseSchema = message.getResponse();
            output.setTypeInfo(createTypeInfoFromSchema(responseSchema));
        }
        
        return output;
    }
    
    /**
     * 从 Avro Schema 创建 MdTypeInfo
     */
    private MdTypeInfo createTypeInfoFromSchema(Schema schema) {
        if (schema == null) {
            return createVoidTypeInfo();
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
            case NULL:
                return createVoidTypeInfo();
            case ARRAY:
                return createArrayTypeInfo(schema.getElementType());
            case MAP:
                return createMapTypeInfo(schema.getValueType());
            case UNION:
                return createUnionTypeInfo(schema);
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
     * 创建 void 类型信息
     */
    private MdTypeInfo createVoidTypeInfo() {
        MdTypeInfo typeInfo = new MdTypeInfo();
        typeInfo.setPrimitive(true);
        typeInfo.setPresentableText("void");
        
        // 设置代码信息
        CodeInfoSpec spec = new CodeInfoSpec("void", CodeSpecType.TYPE);
        spec.setCanonicalText("void");
        spec.setPresentableText("void");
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
     * 创建联合类型信息
     */
    private MdTypeInfo createUnionTypeInfo(Schema unionSchema) {
        List<Schema> types = unionSchema.getTypes();
        
        // 检查是否为可选类型 (null + 其他类型)
        if (types.size() == 2) {
            Schema nullSchema = null;
            Schema nonNullSchema = null;
            
            for (Schema type : types) {
                if (type.getType() == Schema.Type.NULL) {
                    nullSchema = type;
                } else {
                    nonNullSchema = type;
                }
            }
            
            if (nullSchema != null && nonNullSchema != null) {
                // 这是一个可选类型，返回非空类型
                return createTypeInfoFromSchema(nonNullSchema);
            }
        }
        
        // 复杂联合类型，返回 Object
        return createPrimitiveTypeInfo("java.lang.Object", MdType.OBJECT);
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
     * 检查是否为可选类型
     */
    private boolean isOptional(Schema schema) {
        if (schema.getType() == Schema.Type.UNION) {
            List<Schema> types = schema.getTypes();
            return types.size() == 2 && types.stream().anyMatch(s -> s.getType() == Schema.Type.NULL);
        }
        return false;
    }
    
    /**
     * 获取简单类型名称
     */
    private String getSimpleTypeName(String canonicalText) {
        if (canonicalText == null) {
            return "Object";
        }
        int lastDot = canonicalText.lastIndexOf('.');
        return lastDot >= 0 ? canonicalText.substring(lastDot + 1) : canonicalText;
    }
    
    /**
     * 获取类型的规范文本
     */
    private String getCanonicalText(MdTypeInfo typeInfo) {
        if (typeInfo != null && typeInfo.getCodeInformation() != null) {
            return typeInfo.getCodeInformation().getCanonicalText();
        }
        return "java.lang.Object";
    }
}
