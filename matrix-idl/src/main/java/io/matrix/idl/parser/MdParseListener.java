package io.matrix.idl.parser;

import io.matrix.avro.ParseContext;
import io.matrix.avro.Schema;

import java.util.*;

public class MdParseListener {
    private final ParseContext parseContext = new ParseContext();
    private final Set<String> resolvedSchemas = new HashSet<>();
    private final List<Exception> errors = new ArrayList<>();

    private MdParseListener() {
    }

    public ParseContext getParseContext() {
        return parseContext;
    }

    public void setResolved(Schema schema) {
        resolvedSchemas.add(schema.getFullName());
    }

    public void add(Schema schema) {
        schema.addAlias(schema.getName(), "");
        parseContext.put(schema);
    }

    public boolean isResolved(String className) {
        return resolvedSchemas.contains(className);
    }

    public List<Schema> resolveAllSchemas() {
        return parseContext.resolveAllSchemas();
    }

    public void addError(Exception ex) {
        errors.add(ex);
    }

    public List<Exception> getErrors() {
        return errors;
    }

    public static MdParseListener of(Schema... schemas) {
        MdParseListener listener = new MdParseListener();
        buildInSchemas.forEach(listener::add);
        Arrays.stream(schemas).forEach(listener::add);
        // 标记已解析
        buildInSchemas.forEach(listener::setResolved);
        Arrays.stream(schemas).forEach(listener::setResolved);
        return listener;
    }

    private static Set<Schema> buildInSchemas = new HashSet<>();

    public static void setBuildInSchemas(Set<Schema> schemas) {
        if (buildInSchemas == null) {
            throw new IllegalStateException("框架数据类型不能为空");
        }
        buildInSchemas = schemas;
    }
}
