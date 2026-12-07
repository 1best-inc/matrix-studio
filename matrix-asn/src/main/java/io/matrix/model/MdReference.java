package io.matrix.model;

import lombok.Data;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
public class MdReference {
    private String name;
    private String displayName;
    private String namespace;

    public MdReference() {

    }

    public MdReference(String name, String displayName, String namespace) {
        this.name = name;
        this.displayName = displayName;
        this.namespace = namespace;
    }

    public final String validQname() {
        if (this.name == null)
            return null;
        if (this.namespace == null)
            return null;
        return "{" + namespace + "}" + name;
    }
}
