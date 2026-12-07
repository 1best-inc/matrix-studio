package io.matrix.codegen.template;

import io.matrix.codegen.GenerateContext;
import io.matrix.codegen.TemplateEngine;
import io.matrix.model.MdBlueprint;
import io.matrix.model.MdKind;
import io.matrix.model.Metadata;
import io.matrix.model.StringExt;
import io.matrix.model.file.MdDomainObject;
import io.matrix.model.file.MdFile;
import io.matrix.model.filter.CommonFilters;
import io.matrix.model.filter.ElementFilter;
import io.matrix.model.filter.FilterContext;
import io.matrix.model.filter.MetadataFinder;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.RuntimeConstants;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;

import java.io.StringWriter;
import java.util.*;

public class EvalByVelocity implements TemplateEngine {

    protected final VelocityEngine engine;

    public EvalByVelocity() {
        this.engine = createVelocityEngine();
    }

    protected VelocityEngine createVelocityEngine() {
        Properties p = new Properties();
        p.setProperty(RuntimeConstants.RESOURCE_LOADER, "classpath");
        p.setProperty("classpath.resource.loader.class", ClasspathResourceLoader.class.getName());
        p.setProperty(RuntimeConstants.INPUT_ENCODING, "UTF-8");

        VelocityEngine ve = new VelocityEngine();
        ve.init(p);
        return ve;
    }

    @Override
    public String name() {
        return "velocity";
    }

    @Override
    public EvalResult evaluate(String template, Map<String, Object> propMap, Metadata metadata) {
        if (template == null) {
            return EvalResult.empty();
        }
        GenerateContext ctx = (GenerateContext) propMap.get("context");
        Map<String, Object> ctxMap = new HashMap<>(propMap);
        ctxMap.put("current", metadata);
        if (metadata instanceof MdFile) {
            MdFile file = (MdFile) metadata;
            ctxMap.putIfAbsent("file", file);
            ctxMap.putIfAbsent("PACKAGE_NAME", file.getNamespace());
            ctxMap.putIfAbsent("NAME", file.getName());
        }
        ctxMap.put("meta", metadata);

        ctxMap.put("propMap", ctxMap);
        ctxMap.putIfAbsent("StrExt", StringExt.class);
        ctxMap.put("TemplateUtil", new TemplateUtil(ctx));
        ctxMap.put("FindUtil", new FindUtil(metadata, ctx.getBlueprint()));
        ImportUtil importUtil = new ImportUtil();
        ctxMap.putIfAbsent("ImportUtil", importUtil);
        ContextUtil contextUtil = new ContextUtil();
        ctxMap.putIfAbsent("ContextUtil", contextUtil);

        VelocityContext context = new VelocityContext(ctxMap);
        StringWriter writer = new StringWriter();
        // 使用 evaluate 方法直接渲染字符串模板
        engine.evaluate(context, writer, "matrix-gen", template);
        return EvalResult.builder()
                .imports(importUtil.getImports())
                .content(writer.toString())
                .ctx(contextUtil.getContext())
                .build();
    }

    // 模板工具类
    public class TemplateUtil {
        private GenerateContext ctx;

        public TemplateUtil(GenerateContext ctx) {
            this.ctx = ctx;
        }

        public String evaluate(String templateName, Map<String, Object> propMap, Metadata metadata) {
            String template = ctx.getTemplate(templateName);
            EvalResult result = EvalByVelocity.this.evaluate(template, propMap, metadata);
            return result.getContent();
        }
    }

    // 导入工具类
    public class ImportUtil {
        protected Set<String> imports;

        ImportUtil() {
            imports = new HashSet<>();
        }

        public Set<String> getImports() {
            return imports;
        }

        public void add(String className) {
            imports.add(className);
        }

        public String generate() {
            StringBuilder sb = new StringBuilder();
            imports.forEach(s -> sb.append("import ").append(s).append(";\n"));
            return sb.toString();
        }
    }

    // 查找工具类
    public class FindUtil {
        private Metadata metadata;
        private MdBlueprint blueprint;

        public FindUtil(Metadata metadata, MdBlueprint blueprint) {
            this.metadata = metadata;
            this.blueprint = blueprint;
        }

        public MdDomainObject findAggregateRoot() {
            Metadata meta = metadata;
            return MetadataFinder.findFirst(meta, MdKind.DOMAIN_OBJECT, CommonFilters.byAggregateRoot());
        }

        public List<? extends Metadata> findAllEntity() {
            Metadata meta = metadata;
            if (meta instanceof MdFile file) {
                return MetadataFinder.findAll(blueprint, MdKind.DOMAIN_OBJECT, CommonFilters.byAggregateRootOrEntity(file.getDomainCode()));
            }
            return MetadataFinder.findAll(meta, MdKind.DOMAIN_OBJECT, CommonFilters.byAggregateRootOrEntity());
        }

        public List<? extends Metadata> findField(MdFile mdFile, boolean excludeList, boolean excludeMap, boolean excludeValueObject, boolean excludeEntity) {
            // 根据排除选项创建过滤器
            List<ElementFilter<FilterContext>> excludeFilters = new ArrayList<>();

            if (excludeList) {
                excludeFilters.add(CommonFilters.byListField());
            }
            if (excludeMap) {
                excludeFilters.add(CommonFilters.byMapField());
            }
            if (excludeValueObject) {
                excludeFilters.add(CommonFilters.byDomainTypeField("VALUE_OBJECT"));
            }
            if (excludeEntity) {
                excludeFilters.add(CommonFilters.byEntityField());
            }

            // 构建最终过滤器
            ElementFilter<FilterContext> filter;
            if (excludeFilters.isEmpty()) {
                // 没有排除条件，返回所有字段
                filter = CommonFilters.all();
            } else {
                // 排除指定类型的字段：NOT (A OR B OR C) = NOT A AND NOT B AND NOT C
                ElementFilter<FilterContext> excludeAny = CommonFilters.anyOf(excludeFilters.toArray(new ElementFilter[0]));
                filter = ctx -> !excludeAny.test(ctx);
            }

            // 直接在传入的MdFile中查找字段
            return MetadataFinder.findAll(mdFile, MdKind.FIELD, filter);
        }
    }

    // 上下文工具类
    public class ContextUtil {
        private Map<String, Object> contextMap;

        ContextUtil() {
            contextMap = new HashMap<>();
        }

        public Map<String, Object> getContext() {
            return contextMap;
        }

        public <T> T getContext(String key) {
            return (T) contextMap.get(key);
        }

        public <T> void put(String key, T value) {
            contextMap.put(key, value);
        }
    }
}
