package io.matrix.model.code;

import lombok.Data;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
public class CodeInformation {
    private CodeInfoSpec spec;

    public CodeInformation(CodeInfoSpec spec) {
        this.spec = spec;
    }

    public String getCanonicalText() {
        return null != spec ? spec.getCanonicalText() : null;
    }

    public String getSimpleName() {
        return null != spec ? spec.getName() : null;
    }

    public static CodeInformation fromJson(String source) {
        return null;
    }

    public String toJson() {
        return null;
    }
}
