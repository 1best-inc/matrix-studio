package io.matrix.model;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
public final class MdExtInfo {
    private Map<String, Object> attributes;
    private String filePath;
    private Integer lineNumber;

    public static MdExtInfo fromJson(String source) {
        return null;
    }

    public String toJson() {
        return null;
    }

    public Object getAttr(String key) {
        return attributes != null ? attributes.get(key) : null;
    }

    public void putAttr(String key, Object value) {
        if (attributes == null) {
            attributes = new HashMap<>();
        }
        attributes.put(key, value);
    }
}
