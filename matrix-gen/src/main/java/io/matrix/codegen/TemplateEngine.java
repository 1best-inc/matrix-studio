package io.matrix.codegen;

import io.matrix.model.Metadata;
import lombok.Builder;
import lombok.Data;

import java.util.Map;
import java.util.Set;

public interface TemplateEngine {
    /**
     * 模板引擎扩展点
     */
    String EXTENSION_KEY = "EXT_" + TemplateEngine.class.getName();

    String name();

    EvalResult evaluate(String template, Map<String, Object> propMap, Metadata current);

    @Data
    @Builder
    class EvalResult {
        private Set<String> imports;
        private Map<String, Object> ctx;
        private String content;

        public static EvalResult empty() {
            return EvalResult.builder()
                    .build();
        }

        public <T> T getCtxProperty(String key) {
            return (T) ctx.get(key);
        }
    }
}
