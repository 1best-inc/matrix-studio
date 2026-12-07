package io.matrix.parse.convert;

import com.fasterxml.jackson.databind.JsonNode;
import io.matrix.avro.AvroElement;
import io.matrix.model.MdAnnotator;
import io.matrix.model.Metadata;
import io.matrix.model.element.MdAnnotation;
import io.matrix.parse.ParsingContext;
import io.matrix.parse.ParsingRule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class BaseParsingRule<T extends Metadata> implements ParsingRule<T> {
    protected final String[] annotations;

    protected BaseParsingRule(String... annotations) {
        this.annotations = annotations;
    }

    @Override
    public boolean match(ParsingContext context) {
        return null != context.getUnique(annotations);
    }

    /**
     * 解析Avro元素中的Matrix注解
     *
     * @param element         Avro元素（Schema、Protocol、Field、Message等）
     * @param annotationNames 要解析的注解名称数组
     * @return 解析出的MdAnnotation列表
     */
    protected List<MdAnnotation> parseAnnotation(AvroElement element, String[] annotationNames) {
        List<MdAnnotation> annotations = new ArrayList<>();
        if (element == null || annotationNames == null) {
            return annotations;
        }

        Map<String, List<JsonNode>> allProps = element.getAllProps();
        if (allProps == null || allProps.isEmpty()) {
            return annotations;
        }

        // 遍历指定的注解名称数组
        for (String annotationName : annotationNames) {
            List<JsonNode> propValues = allProps.get(annotationName);
            if (propValues != null && !propValues.isEmpty()) {
                // 通常一个注解只有一个值，取第一个
                JsonNode propValue = propValues.get(0);
                Object value = parseAnnotationValue(propValue);
                annotations.add(MdAnnotation.of(annotationName, value));
            }
        }

        return annotations;
    }

    protected void parseAnnotation(AvroElement element, MdAnnotator annotator) {
        if (element == null || annotator == null) {
            return;
        }
        Map<String, List<JsonNode>> allProps = element.getAllProps();
        if (allProps != null) {
            // 创建新的Map来避免类型问题
            Map<String, List<?>> safeProps = new HashMap<>(allProps);
            annotator.setAllProps(safeProps);
        }
    }


    /**
     * 解析注解值，支持不同类型的JsonNode
     *
     * @param jsonNode JSON节点
     * @return 解析后的值
     */
    private Object parseAnnotationValue(JsonNode jsonNode) {
        if (jsonNode == null || jsonNode.isNull()) {
            return null;
        }

        if (jsonNode.isTextual()) {
            return jsonNode.asText();
        } else if (jsonNode.isBoolean()) {
            return jsonNode.asBoolean();
        } else if (jsonNode.isInt()) {
            return jsonNode.asInt();
        } else if (jsonNode.isLong()) {
            return jsonNode.asLong();
        } else if (jsonNode.isDouble()) {
            return jsonNode.asDouble();
        } else if (jsonNode.isObject()) {
            // 对于复杂对象，返回JSON字符串
            return jsonNode.toString();
        } else if (jsonNode.isArray()) {
            // 对于数组，返回JSON字符串
            return jsonNode.toString();
        } else {
            return jsonNode.toString();
        }
    }
}
