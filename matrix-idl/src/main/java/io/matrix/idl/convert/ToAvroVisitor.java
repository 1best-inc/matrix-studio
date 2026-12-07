package io.matrix.idl.convert;

import io.matrix.avro.AvroRuntimeException;
import io.matrix.avro.JsonProperties;
import io.matrix.avro.Protocol;
import io.matrix.avro.Schema;
import io.matrix.model.*;
import io.matrix.model.code.EnumConstant;
import io.matrix.model.context.MdBoundedContext;
import io.matrix.model.element.*;
import io.matrix.model.file.MdEnumObject;
import io.matrix.model.file.MdFile;
import io.matrix.model.visitor.GenericVisitor;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ToAvroVisitor - 将Metadata转换为Avro Schema的访问者
 * <p>
 * 该类实现GenericVisitor接口，提供将各种Metadata节点转换为对应Avro Schema的功能。
 * 主要特性：
 * - 访问者模式实现，支持不同类型的Metadata节点
 * - Schema转换和缓存机制
 * - Protocol消息创建
 * - 类型映射和命名空间管理
 * - 注解处理和属性转换
 */
public class ToAvroVisitor implements GenericVisitor<Schema, Void> {
    private final Map<String, Schema> schemaCache = new HashMap<>();
    private final Map<String, Protocol> protocolCache = new HashMap<>();
    private final Map<String, Protocol.Message> messageCache = new HashMap<>();

    /**
     * 访问蓝图节点
     * 蓝图通常包含多个有界上下文，生成一个包含所有类型的Union Schema
     */
    @Override
    public Schema visit(MdBlueprint blueprint, Void arg) {
        if (blueprint == null || blueprint.getName() == null) {
            return null;
        }

        try {
            List<Schema> schemas = new ArrayList<>();

            // 遍历蓝图中的所有有界上下文
            if (blueprint.getBoundedContexts() != null) {
                for (MdBoundedContext context : blueprint.getBoundedContexts()) {
                    Schema contextSchema = visit(context, arg);
                    if (contextSchema != null) {
                        schemas.add(contextSchema);
                    }
                }
            }

            if (schemas.isEmpty()) {
                return null;
            }

            // 如果只有一个Schema，直接返回
            if (schemas.size() == 1) {
                return schemas.get(0);
            }

            // 多个Schema时创建Union类型
            return Schema.createUnion(schemas);

        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 访问有界上下文节点
     * 有界上下文包含多个文件，生成一个Record Schema包含所有文件的字段
     */
    @Override
    public Schema visit(MdBoundedContext boundedContext, Void arg) {
        if (boundedContext == null || boundedContext.getName() == null) {
            return null;
        }
        for (MdFile file : boundedContext.getFiles()) {
            this.visit(file, arg);
        }
        return null;
    }

    /**
     * 访问文件节点
     * 根据文件类型生成对应的Schema（Record或Enum）
     */
    @Override
    public Schema visit(MdFile file, Void arg) {
        if (file == null || file.getName() == null) {
            return null;
        }
        try {
            String fileName = file.getName();
            String namespace = getNamespaceFromFile(file);
            // 检查缓存
            String cacheKey = namespace + "." + fileName;
            if (schemaCache.containsKey(cacheKey)) {
                return schemaCache.get(cacheKey);
            }
            Schema fileSchema;
            // 判断是否为枚举类型
            if (isEnumFile(file)) {
                fileSchema = createEnumSchema(file, fileName, namespace);
            } else {
                fileSchema = createRecordSchema(file, fileName, namespace);
            }
            if (fileSchema != null) {
                // 处理注解属性
                addAnnotationProperties(file, fileSchema);
                // 缓存结果
                schemaCache.put(cacheKey, fileSchema);
            }
            return fileSchema;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 访问字段节点
     * 将字段转换为Schema.Field
     */
    @Override
    public Schema visit(MdField field, Void arg) {
        if (field == null || field.getName() == null) {
            return null;
        }

        try {
            // 根据字段类型信息创建Schema
            Schema fieldSchema = typeInfoToSchema(field.getTypeInfo());
            if (fieldSchema == null) {
                // 如果无法确定类型，使用string作为默认类型
                fieldSchema = Schema.create(Schema.Type.STRING);
            }
            return fieldSchema;
        } catch (Exception e) {
            return Schema.create(Schema.Type.STRING);
        }
    }

    /**
     * 访问方法节点
     * 方法不直接转换为Schema，而是用于Protocol的消息定义
     */
    @Override
    public Schema visit(MdMethod method, Void arg) {
        if (method == null || method.getName() == null) {
            return null;
        }
        // 创建Protocol.Message并缓存
        String namespace = "default"; // 可以从上下文获取
        Protocol.Message message = createProtocolMessage(method, namespace);
        if (message != null) {
            messageCache.put(method.getName(), message);
        }
        // 返回方法的请求Schema
        return createArgumentSchema(method);
    }

    /**
     * 访问参数节点
     * 将参数转换为对应的Schema类型
     */
    @Override
    public Schema visit(MdParameter parameter, Void arg) {
        if (parameter == null || parameter.getName() == null) {
            return null;
        }

        try {
            // 根据参数类型信息创建Schema
            Schema paramSchema = typeInfoToSchema(parameter.getTypeInfo());

            if (paramSchema == null) {
                // 如果无法确定类型，使用string作为默认类型
                paramSchema = Schema.create(Schema.Type.STRING);
            }
            return paramSchema;
        } catch (Exception e) {
            return Schema.create(Schema.Type.STRING);
        }
    }

    /**
     * 访问注解节点
     * 注解不直接转换为Schema，而是作为属性添加到其他Schema中
     */
    @Override
    public Schema visit(MdAnnotation annotation, Void arg) {
        // 注解本身不转换为Schema，而是作为属性处理
        return null;
    }

    // ========== 辅助方法 ==========

    /**
     * 从文件获取命名空间
     */
    private String getNamespaceFromFile(MdFile file) {
        // 可以根据文件的包路径或其他信息确定命名空间
        return file.getNamespace();
    }

    /**
     * 判断文件是否为枚举类型
     */
    private boolean isEnumFile(MdFile file) {
        // 简单判断：如果文件没有字段但有方法，或者有特定的注解，可能是枚举
        // 这里可以根据实际需求调整判断逻辑
        return file.getKind() == MdKind.ENUM_OBJECT;
    }

    /**
     * 创建枚举Schema
     */
    private Schema createEnumSchema(MdFile file, String fileName, String namespace) {
        List<String> symbols = new ArrayList<>();

        MdEnumObject enumObject = (MdEnumObject) file;
        // 从方法名或其他信息提取枚举值
        if (enumObject.getConstants() != null) {
            for (EnumConstant constant : enumObject.getConstants()) {
                symbols.add(constant.getName());
            }
        }
        // 如果没有找到枚举值，添加默认值
        if (symbols.isEmpty()) {
            symbols.add("UNKNOWN");
        }
        return Schema.createEnum(fileName, cleanDescription(fileName, file.getDescription()), namespace, symbols);
    }

    /**
     * 创建记录Schema
     */
    public Schema createRecordSchema(MdFile file, String fileName, String namespace) {
        List<Schema.Field> fields = new ArrayList<>();

        // 处理文件中的字段
        if (file.getFields() != null) {
            for (MdField mdField : file.getFields()) {
                Schema fieldSchema = visit(mdField, null);
                if (fieldSchema != null) {
                    Schema.Field schemaField = new Schema.Field(
                            mdField.getName(),
                            fieldSchema,
                            cleanDescription(mdField.getName(), mdField.getDescription()),
                            (Object) null
                    );
                    // 处理字段注解
                    addAnnotationProperties(mdField, schemaField);
                    fields.add(schemaField);
                }
            }
        }

        Schema schema = Schema.createRecord(fileName, cleanDescription(fileName, file.getDescription()), namespace, false, fields);
        addAnnotationProperties(file, schema);
        return schema;
    }

    /**
     * 将类型信息转换为Schema
     */
    private Schema typeInfoToSchema(MdTypeInfo typeInfo) {
        if (typeInfo == null) {
            return Schema.create(Schema.Type.STRING);
        }

        // 根据MdTypeInfo的实际结构来实现类型映射
        String typeName = typeInfo.getSimpleName();
        if (typeName == null) {
            return Schema.create(Schema.Type.STRING);
        }

        typeName = typeName.toLowerCase();
        switch (typeName) {
            case "string":
            case "java.lang.string":
                return Schema.create(Schema.Type.STRING);
            case "int":
            case "integer":
            case "java.lang.integer":
                return Schema.create(Schema.Type.INT);
            case "long":
            case "java.lang.long":
                return Schema.create(Schema.Type.LONG);
            case "float":
            case "java.lang.float":
                return Schema.create(Schema.Type.FLOAT);
            case "double":
            case "java.lang.double":
                return Schema.create(Schema.Type.DOUBLE);
            case "boolean":
            case "java.lang.boolean":
                return Schema.create(Schema.Type.BOOLEAN);
            case "byte[]":
            case "bytes":
                return Schema.create(Schema.Type.BYTES);
            default:
                MdType metaType = typeInfo.getType();
                if (metaType != null) {
                    switch (metaType) {
                        case LIST:
                        case SET: {
                            List<MdTypeInfo> items = typeInfo.getItemTypes();
                            Schema elementSchema = (items != null && !items.isEmpty())
                                    ? typeInfoToSchema(items.get(0))
                                    : Schema.create(Schema.Type.STRING);
                            return Schema.createArray(elementSchema);
                        }
                        case MAP: {
                            List<MdTypeInfo> items = typeInfo.getItemTypes();
                            Schema valueSchema = (items != null && items.size() > 1)
                                    ? typeInfoToSchema(items.get(1))
                                    : Schema.create(Schema.Type.STRING);
                            return Schema.createMap(valueSchema);
                        }
                        default:
                            io.matrix.model.code.CodeInformation ci = typeInfo.getCodeInformation();
                            io.matrix.model.code.CodeInfoSpec spec = ci != null ? ci.getSpec() : null;
                            String name = spec != null ? spec.getName() : null;
                            if (name == null || name.isEmpty()) {
                                name = typeInfo.getPresentableText();
                                if (name != null && name.contains("<")) {
                                    name = name.substring(0, name.indexOf('<'));
                                }
                            }
                            return Schema.createRecord(name != null ? name : "Object", null, "", false, new ArrayList<>());
                    }
                }
                io.matrix.model.code.CodeInformation ci = typeInfo.getCodeInformation();
                io.matrix.model.code.CodeInfoSpec spec = ci != null ? ci.getSpec() : null;
                String namespace = spec != null ? spec.getPkg() : null;
                String name = spec != null ? spec.getName() : null;
                if (name == null || name.isEmpty()) {
                    name = typeInfo.getPresentableText();
                    if (name != null && name.contains("<")) {
                        name = name.substring(0, name.indexOf('<'));
                    }
                }
                return Schema.createRecord(name != null ? name : "Object", null, namespace, false, new ArrayList<>());
        }
    }

    /**
     * 添加注解属性到Schema或Field
     */
    public void addAnnotationProperties(Metadata metadata, JsonProperties jsonProperties) {
        if (metadata == null || jsonProperties == null) {
            return;
        }

        // 处理MdElement的注解 (annotations)
        if (metadata instanceof io.matrix.model.MdAnnotator) {
            io.matrix.model.MdAnnotator annotator = (io.matrix.model.MdAnnotator) metadata;
            if (annotator.getAnnotations() != null) {
                for (io.matrix.model.element.MdAnnotation annotation : annotator.getAnnotations()) {
                    String name = annotation.getName();
                    if (isReserved(name)) {
                        continue;
                    }
                    Object value = annotation.getValue();
                    if (value != null) {
                        safeAddProp(jsonProperties, name, value);
                    }
                }
            }
        }

        // 处理扩展属性 (ext)
        if (metadata.getExt() != null && metadata.getExt().getAttributes() != null) {
            Map<String, Object> attrs = metadata.getExt().getAttributes();
            for (Map.Entry<String, Object> entry : attrs.entrySet()) {
                String key = entry.getKey();
                if (isReserved(key)) {
                    continue;
                }
                // 如果属性名已经存在（可能是通过注解添加的），则跳过
                if (jsonProperties.getObjectProps().containsKey(key)) {
                    continue;
                }
                safeAddProp(jsonProperties, key, entry.getValue());
            }
        }
    }

    private void safeAddProp(JsonProperties jsonProperties, String name, Object value) {
        try {
            jsonProperties.addProp(name, value);
        } catch (AvroRuntimeException e) {
            // 忽略保留字错误，防止因属性名冲突导致的转换失败
        }
    }

    private boolean isReserved(String name) {
        if (name == null) {
            return false;
        }
        // Avro保留字列表
        switch (name) {
            case "name":
            case "doc":
            case "type":
            case "aliases":
            case "fields":
            case "items":
            case "values":
            case "symbols":
            case "size":
            case "namespace":
            case "default":
            case "order":
                // Protocol reserved
            case "protocol":
            case "messages":
            case "types":
                // Message reserved
            case "request":
            case "response":
            case "errors":
            case "one-way":
                return true;
            default:
                return false;
        }
    }

    private String cleanDescription(String name, String description) {
        if (description == null || description.trim().isEmpty()) {
            return null;
        }
        if (name != null && description.trim().equals(name.trim())) {
            return null;
        }
        return description;
    }

    /**
     * 创建Protocol消息
     * 用于处理方法转换为Protocol消息
     */
    public Protocol.Message createProtocolMessage(MdMethod method, String namespace) {
        if (method == null || method.getName() == null) {
            return null;
        }

        try {
            // 创建一个临时的Protocol实例用于创建消息
            Protocol protocol = new Protocol(method.getName() + "Protocol", null, namespace);
            // 创建请求Schema
            Schema requestSchema = createArgumentSchema(method);
            // 创建响应Schema
            Schema responseSchema = createReturnSchema(method);
            // 使用Protocol的工厂方法创建消息
            Protocol.Message message;
            if (responseSchema == null || responseSchema.getType() == Schema.Type.NULL) {
                // 单向消息
                message = protocol.createMessage(
                        method.getName(),
                        cleanDescription(method.getName(), method.getDescription()),
                        java.util.Collections.emptyMap(),
                        requestSchema
                );
            } else {
                // 双向消息
                message = protocol.createMessage(
                        method.getName(),
                        cleanDescription(method.getName(), method.getDescription()),
                        java.util.Collections.emptyMap(),
                        requestSchema,
                        responseSchema,
                        Protocol.SYSTEM_ERRORS
                );
            }
            this.addAnnotationProperties(method, message);
            return message;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 创建请求Schema
     */
    private Schema createArgumentSchema(MdMethod method) {
        List<Schema.Field> fields = new ArrayList<>();

        if (method.getInputs() != null) {
            for (int i = 0; i < method.getInputs().size(); i++) {
                MdInput input = method.getInputs().get(i);
                Schema paramSchema = typeInfoToSchema(input.getTypeInfo());
                if (paramSchema != null) {
                    Schema.Field field = new Schema.Field(
                            input.getName() != null ? input.getName() : "param" + i,
                            paramSchema,
                            cleanDescription(input.getName(), input.getDescription()),
                            null
                    );
                    fields.add(field);
                }
            }
        }

        return Schema.createRecord(
                method.getName() + "Request",
                "Request for " + method.getName(),
                null,
                false,
                fields
        );
    }

    /**
     * 创建响应Schema
     */
    private Schema createReturnSchema(MdMethod method) {
        if (method.getOutput() == null) {
            return Schema.create(Schema.Type.NULL);
        }
        return typeInfoToSchema(method.getOutput().getTypeInfo());
    }

    /**
     * 获取转换结果
     *
     * @return 包含所有转换结果的Result对象
     */
    public Result getResult() {
        return new Result(this);
    }

    /**
     * 获取生成的Schema缓存
     */
    public Map<String, Schema> getSchemaCache() {
        return new HashMap<>(schemaCache);
    }

    /**
     * 获取生成的Protocol缓存
     */
    public Map<String, Protocol> getProtocolCache() {
        return new HashMap<>(protocolCache);
    }

    /**
     * 获取生成的Message缓存
     */
    public Map<String, Protocol.Message> getMessageCache() {
        return new HashMap<>(messageCache);
    }

    /**
     * 清空缓存
     */
    public void clearCache() {
        schemaCache.clear();
        protocolCache.clear();
        messageCache.clear();
    }

    /**
     * 转换统计信息
     */
    @Data
    public static class ConversionStats {
        private final int schemaCount;
        private final int protocolCount;
        private final int messageCount;
        private final int totalElementCount;

        public ConversionStats(int schemaCount, int protocolCount, int messageCount, int totalElementCount) {
            this.schemaCount = schemaCount;
            this.protocolCount = protocolCount;
            this.messageCount = messageCount;
            this.totalElementCount = totalElementCount;
        }

        @Override
        public String toString() {
            return String.format("ConversionStats{schemas=%d, protocols=%d, messages=%d, total=%d}",
                    schemaCount, protocolCount, messageCount, totalElementCount);
        }
    }
}
