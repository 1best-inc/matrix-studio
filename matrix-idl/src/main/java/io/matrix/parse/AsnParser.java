package io.matrix.parse;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import io.matrix.annotation.MatrixAnnotations;
import io.matrix.avro.Protocol;
import io.matrix.avro.Schema;
import io.matrix.avro.reflect.ReflectData;
import io.matrix.model.file.MdFile;
import io.matrix.parse.convert.*;

import java.lang.annotation.Annotation;

public class AsnParser {
    private static final Multimap<String, ParsingRule> parseRules = LinkedHashMultimap.create();
    private static final EnumRule ENUM_RULE = new EnumRule();

    static {
        // 按照 MatrixAnnotations 中的定义顺序注册解析规则
        // 0. 编译单元注解
        registerStaticRule(MatrixAnnotations.ASSET_CLASS, new CompileUnitRule());

        // 1. 领域模型注解 - DOMAIN_OBJECT
        registerStaticRule(MatrixAnnotations.DOMAIN_OBJECT_CLASS, new DomainObjectRule());

        // 2. 行为注解 - COMMAND, QUERY
        registerStaticRule(MatrixAnnotations.COMMAND_CLASS, new CommandRule());
        registerStaticRule(MatrixAnnotations.QUERY_CLASS, new QueryRule());

        // 3. 服务注解 - DOMAIN_SERVICE, APPLICATION_SERVICE, BIZ_CAPACITY_SERVICE, JOB_PROCESSOR
        registerStaticRule(MatrixAnnotations.DOMAIN_SERVICE_CLASS, new DomainServiceRule());
        registerStaticRule(MatrixAnnotations.APPLICATION_SERVICE_CLASS, new ApplicationServiceRule());
        registerStaticRule(MatrixAnnotations.BIZ_CAPACITY_SERVICE_CLASS, new BizCapacityServiceRule());
        registerStaticRule(MatrixAnnotations.JOB_PROCESSOR_CLASS, new JobProcessorRule());

        // 4. 事件注解 - DOMAIN_EVENT, DOMAIN_EVENT_CONSUMER
        registerStaticRule(MatrixAnnotations.DOMAIN_EVENT_CLASS, new DomainEventRule());
        registerStaticRule(MatrixAnnotations.DOMAIN_EVENT_CONSUMER_CLASS, new DomainEventConsumerRule());

        // 5. 枚举注解 - ENUM_OBJECT
//        registerStaticRule(MatrixAnnotations.ENUM_OBJECT_CLASS, new EnumRule());
    }

    private AsnParser() {
    }

    private static void registerStaticRule(Class<? extends Annotation> clazz, ParsingRule rule) {
        parseRules.put(clazz.getSimpleName(), rule);
    }

    private static void registerStaticRule(String annotation, ParsingRule rule) {
        parseRules.put(annotation, rule);
    }

    public <T extends MdFile> T parse(ParsingContext parsingContext) {
        String clazzAnnotation = parsingContext.getUnique(MatrixAnnotations.RECORD_ANNOTATION_CLASSES);
        if (clazzAnnotation == null) {
            clazzAnnotation = parsingContext.getUnique(MatrixAnnotations.PROTOCOL_ANNOTATION_CLASSES);
        }
        if (clazzAnnotation == null) {
            clazzAnnotation = parsingContext.getUnique(MatrixAnnotations.ASSET_CLASS);
        }
        if (clazzAnnotation == null && ENUM_RULE.match(parsingContext)) {
            return (T) ENUM_RULE.parse(parsingContext);
        } else {
            return (T) parseRules.get(clazzAnnotation).stream()
                    .filter(rule -> rule.match(parsingContext))
                    .findFirst()
                    .map(rule -> rule.parse(parsingContext))
                    .orElse(null);
        }
    }

    // 删除parseNested方法

    public <T extends MdFile> T parse(Class<?> clazz) {
        String clazzAnnotation = getUnique(clazz, MatrixAnnotations.RECORD_ANNOTATION_CLASSES);
        if (clazzAnnotation != null) {
            final ParsingContext parsingContext = ParsingContext.of(toSchema(clazz));
            return (T) parseRules.get(clazzAnnotation).stream()
                    .filter(rule -> rule.match(parsingContext))
                    .findFirst()
                    .map(rule -> rule.parse(parsingContext))
                    .orElse(null);
        }
        clazzAnnotation = getUnique(clazz, MatrixAnnotations.PROTOCOL_ANNOTATION_CLASSES);
        if (clazzAnnotation != null) {
            final ParsingContext parsingContext = ParsingContext.of(toProtocol(clazz));
            return (T) parseRules.get(clazzAnnotation).stream()
                    .filter(rule -> rule.match(parsingContext))
                    .findFirst()
                    .map(rule -> rule.parse(parsingContext))
                    .orElse(null);
        }
        return null;
    }

    private String getUnique(Class<?> clazz, Class<? extends Annotation>... annotations) {
        for (Class<? extends Annotation> annotationClass : annotations) {
            Annotation annotation = clazz.getAnnotation(annotationClass);
            if (annotation != null) {
                return annotationClass.getSimpleName();
            }
        }
        return null;
    }

    public static Schema toSchema(Class<?> clazz) {
        return ReflectData.get().getSchema(clazz);
    }

    public static Protocol toProtocol(Class<?> clazz) {
        return ReflectData.get().getProtocol(clazz);
    }

    // 新增静态方法
    // 方案2：使用更语义化的静态方法名
    public static <T extends MdFile> T parseElement(ParsingContext parsingContext) {
        return AsnParser.get().parse(parsingContext);
    }

    public static <T extends MdFile> T parseClass(Class<?> clazz) {
        return AsnParser.get().parse(clazz);
    }

    public static <T extends MdFile> T parseSchema(Schema schema) {
        return AsnParser.get().parse(ParsingContext.of(schema));
    }

    public static <T extends MdFile> T parseProtocol(Protocol protocol) {
        return AsnParser.get().parse(ParsingContext.of(protocol));
    }

    private static class SingletonHolder {
        private static final AsnParser INSTANCE = new AsnParser();
    }

    public static AsnParser get() {
        return SingletonHolder.INSTANCE;
    }
}
