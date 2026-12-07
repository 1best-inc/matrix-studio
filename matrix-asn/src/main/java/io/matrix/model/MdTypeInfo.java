package io.matrix.model;

import io.matrix.model.code.CodeInformation;
import lombok.Data;

import java.util.List;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
public class MdTypeInfo {
    private MdReference objectName;
    private List<MdTypeInfo> itemTypes;
    private boolean collectable;
    private MdType type = MdType.STRING;
    private boolean primitive;
    private String presentableText;
    private CodeInformation codeInformation;

    public String getCanonicalText() {
        if (codeInformation != null && codeInformation.getCanonicalText() != null) {
            return codeInformation.getCanonicalText();
        }
        return null;
    }

    public String getSimpleName() {
        if (codeInformation != null && codeInformation.getSimpleName() != null) {
            return codeInformation.getSimpleName();
        }
        return null;
    }

    public String getAvroType() {
        if (primitive) {
            return presentableText.toLowerCase();
        }
        switch (type) {
            case LIST:
            case SET:
                return String.format("array<%s>", itemTypes.get(0).getAvroType());
            case MAP:
                return String.format("map<%s>", itemTypes.get(1).getAvroType());
            default:
                return presentableText;
        }
    }

    public String getGqlType() {
        switch (type) {
            case SHORT:
            case INTEGER:
            case LONG:
                return "Int";
            case FLOAT:
            case DOUBLE:
                return "Float";
            case BOOLEAN:
                return "Boolean";
            case STRING:
                return "String";
            case LIST:
            case SET:
                return String.format("[%s]", itemTypes.get(0).getGqlType());
            default:
                return presentableText;
        }
    }
}
