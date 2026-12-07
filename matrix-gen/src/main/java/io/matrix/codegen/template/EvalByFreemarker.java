package io.matrix.codegen.template;

import io.matrix.codegen.TemplateEngine;
import io.matrix.model.Metadata;

import java.util.Map;

public class EvalByFreemarker implements TemplateEngine {
    @Override
    public String name() {
        return "freemarker";
    }

    @Override
    public EvalResult evaluate(String template, Map<String, Object> propMap, Metadata current) {
        return EvalResult.empty();
    }
}
