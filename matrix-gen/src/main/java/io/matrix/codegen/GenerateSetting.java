package io.matrix.codegen;

import lombok.Builder;
import lombok.Data;
import lombok.Singular;

import java.util.HashMap;
import java.util.Map;

/**
 * 生成配置
 * <p>
 * 包含代码生成的全局配置选项，如包名、作者、输出路径等。
 * </p>
 */
@Data
@Builder
public class GenerateSetting {
    private String author;
    @Singular("extra")
    private Map<String, Object> extra;

    public void putExtra(String key, Object value) {
        if (this.extra == null) {
            this.extra = new HashMap<>();
        }
        try {
            this.extra.put(key, value);
        } catch (UnsupportedOperationException e) {
            this.extra = new HashMap<>(this.extra);
            this.extra.put(key, value);
        }
    }

    public String getExtension(String key, String defaultValue) {
        String value = (String) this.extra.get(key);
        return value == null ? defaultValue : value;
    }
}
