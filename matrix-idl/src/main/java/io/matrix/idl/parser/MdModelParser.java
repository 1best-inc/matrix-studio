package io.matrix.idl.parser;

import io.matrix.avro.Protocol;
import io.matrix.avro.Schema;
import io.matrix.avro.idl.IdlFile;
import io.matrix.avro.idl.IdlReader;
import io.matrix.model.MdBlueprint;
import io.matrix.model.StringExt;
import io.matrix.model.context.MdBoundedContext;
import io.matrix.model.file.MdFile;
import io.matrix.parse.AsnParser;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public class MdModelParser {

    public static final String RESOLVED_SCHEMAS = "resolvedSchemas";

    /**
     * 解析一个脚本，并返回Blueprint
     *
     * @param content
     * @return
     */
    public MdBlueprint parse(String content) {
        try {
            return parseJoined(content, MdParseListener.of());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 校验IDL脚本语法是否正确（支持多个用---分隔的脚本）
     *
     * @param content IDL内容
     * @return 校验结果，包含是否通过及错误信息
     */
    public ValidateResult validate(String content) {
        MdParseListener parseListener = MdParseListener.of();
        MdBlueprint blueprint = null;
        try {
            blueprint = parseJoined(content, parseListener);
        } catch (Exception e) {
            parseListener.addError(e);
        }
        List<Exception> errors = parseListener.getErrors();
        if (errors.isEmpty()) {
            return ValidateResult.success();
        } else {
            List<String> messages = errors.stream()
                    .map(Exception::getMessage)
                    .collect(Collectors.toList());
            return ValidateResult.failure(messages);
        }
    }

    /**
     * 解析一个脚本，并返回Blueprint
     *
     * @param content
     * @return
     */
    public MdBlueprint parse(String content, MdParseListener parseListener) {
        CharStream input = CharStreams.fromString(content);
        return parseStream(input, parseListener);
    }

    /**
     * 解析多个拼接的脚本，并返回Blueprint
     *
     * @param content
     * @return
     */
    public MdBlueprint parseJoined(String content, Schema... schemas) {
        return parseJoined(content, MdParseListener.of(schemas));
    }

    /**
     * 解析多个拼接的脚本，并合并成一个Blueprint
     *
     * @param content
     * @return
     */
    public MdBlueprint parseJoined(String content, MdParseListener parseListener) {
        String[] segments = content.split("---");
        return parseSegments(segments, parseListener);
    }

    /**
     * 解析多个段落，并返回Blueprint
     *
     * @param segments
     * @return
     */
    public MdBlueprint parseSegments(String[] segments, MdParseListener parseListener) {
        return Arrays.stream(segments)
                .filter(StringExt::isNotBlank)
                .map(segment -> {
                    try {
                        return parse(segment, parseListener);
                    } catch (Exception e) {
                        e.printStackTrace();
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .reduce(MdModelParser::merge)
                .orElse(null);
    }

    /**
     * 解析一个文件，并返回Blueprint
     *
     * @param filePath
     * @return
     */
    public MdBlueprint parseFile(String filePath, MdParseListener parseListener) {
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(filePath));
            String content = new String(bytes, StandardCharsets.UTF_8);
            return parseJoined(content, parseListener);
        } catch (IOException e) {
            parseListener.addError(e);
            return null;
        }
    }

    /**
     * 解析多个文件，并返回Blueprint
     *
     * @param filePaths
     * @return
     */
    public MdBlueprint parseFiles(List<String> filePaths, MdParseListener parseListener) {
        return filePaths.stream()
                .map(filePath -> parseFile(filePath, parseListener))
                .filter(Objects::nonNull)
                .reduce(MdModelParser::merge)
                .orElse(null);
    }

    /**
     * 合并两个Blueprint
     *
     * @param blueprint
     * @param other
     * @return
     */
    public static MdBlueprint merge(MdBlueprint blueprint, MdBlueprint other) {
        if (blueprint == null) return other;
        if (other == null) return blueprint;

        if (other.getBoundedContexts() == null) {
            return blueprint;
        }
        for (MdBoundedContext otherContext : other.getBoundedContexts()) {
            MdBoundedContext existing = blueprint.getBoundedContextMap() != null ?
                    blueprint.getBoundedContextMap().get(otherContext.getName()) : null;

            if (existing != null) {
                // 合并文件和注解
                existing.getFiles().addAll(otherContext.getFiles());
                if (otherContext.getAnnotations() != null) {
                    if (existing.getAnnotations() == null) {
                        existing.setAnnotations(new ArrayList<>());
                    }
                    existing.getAnnotations().addAll(otherContext.getAnnotations());
                }
            } else {
                blueprint.addBoundedContext(otherContext);
            }
        }
        return blueprint;
    }

    /**
     * 解析一个输入流，并返回Blueprint
     *
     * @param input
     * @return
     */
    private MdBlueprint parseStream(CharStream input, MdParseListener parseListener) {
        try {
            // 1.从input中解析出IdlFile
            IdlReader idlReader = null != parseListener ? new IdlReader(parseListener.getParseContext()) : new IdlReader();
            IdlFile idlFile = idlReader.parse(null, input.toString());

            if (idlFile == null) {
                return null;
            }

            List<MdFile> mdFiles = new ArrayList<>();

            // 2.优先解析Protocol（如果存在）
            Protocol protocol = idlFile.getProtocol();
            if (protocol != null) {
                MdFile protocolFile = AsnParser.parseProtocol(protocol);
                if (protocolFile != null) {
                    mdFiles.add(protocolFile);
                }
                // Protocol的types会通过getNamedSchemas()获取，无需重复处理
            }

            // 3.解析mainSchema（如果存在且不在namedSchemas中）
            Schema mainSchema = idlFile.getMainSchema();
            if (mainSchema != null) {
                MdFile mainFile = AsnParser.parseSchema(mainSchema);
                if (mainFile != null) {
                    mdFiles.add(mainFile);
                }
            }

            // 4.解析所有命名Schema（排除mainSchema避免重复）
            Map<String, Schema> namedSchemas = idlFile.getNamedSchemas();
            for (Schema schema : namedSchemas.values()) {
                // 避免重复解析mainSchema
                boolean existed = schema == mainSchema || parseListener.isResolved(schema.getFullName());
                if (parseListener != null) {
                    parseListener.setResolved(schema);
                }
                if (existed) {
                    continue;
                }
                MdFile schemaFile = AsnParser.parseSchema(schema);
                if (schemaFile != null) {
                    mdFiles.add(schemaFile);
                }
            }

            // 5.将解析出的Metadata列表组成MdBlueprint
            if (mdFiles.isEmpty()) {
                return null;
            }
            return createBlueprint(mdFiles, parseListener.resolveAllSchemas());
        } catch (Exception e) {
            if (parseListener != null) {
                // 通知监听器解析错误
            }
            parseListener.addError(e);
            return null;
        }
    }

    /**
     * 创建一个Blueprint
     *
     * @param mdFiles
     * @return
     */
    private MdBlueprint createBlueprint(List<MdFile> mdFiles, List<Schema> schemas) {
        MdBlueprint blueprint = new MdBlueprint();
        blueprint.putExtAttr(RESOLVED_SCHEMAS, toMap(schemas));
        // 创建一个默认的BoundedContext来包含所有文件
        MdBoundedContext defaultContext = new MdBoundedContext();
        defaultContext.setName("default");
        // 将所有MdFile添加到BoundedContext中
        for (MdFile mdFile : mdFiles) {
            defaultContext.addFile(mdFile);
        }
        blueprint.addBoundedContext(defaultContext);
        return blueprint;
    }

    private static Map<String, Schema> toMap(List<Schema> schemas) {
        if (schemas == null) {
            return null;
        }
        Map<String, Schema> map = new HashMap<>();
        for (Schema schema : schemas) {
            map.put(schema.getName(), schema);
        }
        return map;
    }

    public static Collection<Schema> getSchemas(MdBlueprint blueprint) {
        Map<String, Schema> schemaMap = getSchemaMap(blueprint);
        if (schemaMap != null) {
            return schemaMap.values();
        }
        List<Schema> schemas = new ArrayList<>();
        for (MdBoundedContext context : blueprint.getBoundedContexts()) {
            for (MdFile file : context.getFiles()) {
                Schema record = Schema.createRecord(file.getName(), file.getDescription(), file.getNamespace(), false, Collections.emptyList());
                schemas.add(record);
            }
        }
        return schemas;
    }

    public static Map<String, Schema> getSchemaMap(MdBlueprint blueprint) {
        Object extAttr = blueprint.getExtAttr(RESOLVED_SCHEMAS);
        return extAttr != null ? (Map<String, Schema>) extAttr : null;
    }
}
