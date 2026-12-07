package io.matrix.parse.convert;

import io.matrix.avro.Protocol;
import io.matrix.avro.Schema;
import io.matrix.model.element.MdField;
import io.matrix.model.element.MdMethod;
import io.matrix.model.file.MdFile;
import io.matrix.parse.ParsingContext;

public abstract class FileParsingRule<T extends MdFile> extends BaseParsingRule<T> {
    private static final FieldRule FIELD_RULE = new FieldRule();
    private static final MethodRule METHOD_RULE = new MethodRule();
    private final Class<T> clazz;

    protected FileParsingRule(Class<T> clazz, String... annotations) {
        super(annotations);
        this.clazz = clazz;
    }

    @Override
    public T parse(ParsingContext context) {
        T instance = createInstance(context);
        switch (context.getKind()) {
            case PROTOCOL:
                readProtocol(context.getElement(), instance);
                parseMethod(context, instance);
                break;
            case RECORD:
                readSchema(context.getElement(), instance);
                parseField(context, instance);
                break;
        }
        return instance;
    }

    protected void readProtocol(Protocol protocol, T instance) {
        // 设置基本信息
        instance.setName(protocol.getName());
        instance.setDisplayName(protocol.getName());
        instance.setDescription(protocol.getDoc());
        
        // 设置命名空间
        if (protocol.getNamespace() != null) {
            instance.setNamespace(protocol.getNamespace());
        }
        
        // 解析注解
        parseAnnotation(protocol, instance);
    }

    protected void readSchema(Schema schema, T instance) {
        // 设置基本信息
        instance.setName(schema.getName());
        instance.setDisplayName(schema.getName());
        instance.setDescription(schema.getDoc());
        
        // 设置命名空间
        if (schema.getNamespace() != null) {
            instance.setNamespace(schema.getNamespace());
        }
        
        // 解析注解
        parseAnnotation(schema, instance);
    }

    protected void parseField(ParsingContext context, T instance) {
        Schema schema = context.getElement();
        schema.getFields().forEach(field -> {
            ParsingContext fieldContext = new ParsingContext(field, instance);
            MdField mdField = FIELD_RULE.parse(fieldContext);
            if (mdField == null) {
                // 忽略无效字段
                return;
            }
            instance.addField(mdField);
        });
    }

    protected void parseMethod(ParsingContext context, T instance) {
        Protocol protocol = context.getElement();
        protocol.getMessages().forEach((name, msg) -> {
            ParsingContext methodContext = new ParsingContext(msg, instance);
            MdMethod mdMethod = METHOD_RULE.parse(methodContext);
            if (mdMethod == null) {
                // 忽略无效方法
                return;
            }
            instance.addMethod(mdMethod);
        });
    }

    protected T createInstance(ParsingContext context) {
        try {
            return (T) clazz.newInstance();
        } catch (InstantiationException e) {
            throw new RuntimeException(e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
