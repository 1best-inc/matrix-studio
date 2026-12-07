package io.matrix.model.element;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.matrix.model.StringExt;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Iterator;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = false)
public class MdAnnotation extends MdElement {
    private String name;
    private Object value;

    @Override
    public <R, A> R accept(GenericVisitor<R, A> v, A arg) {
        return v.visit(this, arg);
    }

    @Override
    public <A> void accept(VoidVisitor<A> v, A arg) {
        v.visit(this, arg);
    }

    public static MdAnnotation of(String name, Object value) {
        MdAnnotation annotation = new MdAnnotation();
        annotation.name = name;
        annotation.value = value;
        return annotation;
    }

    public <T> T getProperty(String name, T defaultValue) {
        if (value instanceof ObjectNode) {
            JsonNode propertyNode = ((ObjectNode) value).get(name);
            if (propertyNode != null) {
                // 从JsonNode中提取实际值
                Object extractedValue = stripFromJsonNode(propertyNode);
                return extractedValue != null ? (T) extractedValue : defaultValue;
            }
            return defaultValue;
        }
        if (value instanceof Map) {
            Object property = ((Map) value).get(name);
            return property != null ? (T) property : defaultValue;
        }
        if (StringExt.isBlank(name)) {
            return (T) value;
        }
        return defaultValue;
    }

    /**
     * 从JsonNode中提取实际值
     */
    private Object stripFromJsonNode(JsonNode jsonNode) {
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
        } else if (jsonNode.isFloat()) {
            return jsonNode.floatValue();
        } else if (jsonNode.isObject()) {
            // 对于复杂对象，可以返回JsonNode本身或转换为Map
            return jsonNode;
        } else if (jsonNode.isArray()) {
            // 对于数组，可以返回JsonNode本身或转换为List
            return jsonNode;
        } else {
            // 其他情况，返回字符串表示
            return jsonNode.asText();
        }
    }

    public <T> T getProperty(String name) {
        return getProperty(name, null);
    }

    public String toAvroString() {
        return String.format("@%s(%s)", name, value.toString());
    }

    public String toJavaString() {
        StringBuilder sb = new StringBuilder();
        if (value instanceof ObjectNode) {
            ObjectNode objectNode = (ObjectNode) value;
            objectNode.fields().forEachRemaining(entry -> 
                sb.append(entry.getKey()).append(" = ").append(formatValueForJava(entry.getValue())).append(","));
        }
        if (value instanceof Map) {
            ((Map<String, Object>) value).forEach((key, val) -> 
                sb.append(key).append(" = ").append(formatValueForJava(val)).append(","));
        }
        if (sb.length() > 0) sb.setLength(sb.length() - 1);
        return String.format("@%s(%s)", name, sb);
    }

    private String formatValueForJava(Object value) {
        if (value == null) return "null";
        if (value instanceof JsonNode) return formatJsonNode((JsonNode) value);
        if (value instanceof java.util.List) return formatList((java.util.List<?>) value);
        if (value instanceof String) return "\"" + value + "\"";
        return value.toString();
    }

    private String formatJsonNode(JsonNode node) {
        if (node.isArray()) {
            StringBuilder sb = new StringBuilder("{");
            node.forEach(item -> sb.append(item.isTextual() ? "\"" + item.asText() + "\"" : item.asText()).append(","));
            if (sb.length() > 1) sb.setLength(sb.length() - 1);
            return sb.append("}").toString();
        }
        return node.isTextual() ? "\"" + node.asText() + "\"" : node.asText();
    }

    private String formatList(java.util.List<?> list) {
        StringBuilder sb = new StringBuilder("{");
        list.forEach(item -> sb.append(item instanceof String ? "\"" + item + "\"" : item).append(","));
        if (sb.length() > 1) sb.setLength(sb.length() - 1);
        return sb.append("}").toString();
    }
}
