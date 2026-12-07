package io.matrix.idl.writer;

import io.matrix.avro.Protocol;
import io.matrix.avro.Schema;
import io.matrix.avro.idl.IdlUtils;
import io.matrix.idl.convert.ToAvroVisitor;
import io.matrix.model.MdBlueprint;
import io.matrix.model.archetype.MdIdlFormat;
import io.matrix.model.element.MdMethod;
import io.matrix.model.file.MdFile;
import io.matrix.model.filter.CommonFilters;
import io.matrix.model.filter.MetadataFinder;
import io.matrix.model.visitor.GenericVisitor;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * 领域模型到MDL脚本的转换访问者
 * 实现了GenericVisitor接口，用于遍历模型结构并生成MDL脚本
 */
public class WriteVisitor implements GenericVisitor<Appendable, Integer> {
    private final Appendable output;
    private final List<MdIdlFormat.OutputItem> format;

    /**
     * 构造函数
     *
     * @param output 输出目标
     */
    public WriteVisitor(Appendable output, List<MdIdlFormat.OutputItem> format) {
        this.output = output;
        this.format = format;
    }

    /**
     * 访问蓝图，生成完整的MDL脚本
     */
    @Override
    public Appendable visit(MdBlueprint blueprint, Integer indentLevel) {
        for (MdIdlFormat.OutputItem item : format) {
            MetadataFinder.findAll(blueprint, CommonFilters.byAssetType(item.getAsset()))
                    .forEach(metadata -> {
                        MdFile file = (MdFile) metadata;
                        String content = write(blueprint, file, item);
                        output.appendLine(indentLevel, content);
                        output.appendLine(indentLevel, "---");
                    });
        }
        return output;
    }

    /**
     * 访问文件
     */
    protected String write(MdBlueprint blueprint, MdFile file, MdIdlFormat.OutputItem item) {
        try {
            ToAvroVisitor visitor = new ToAvroVisitor();
            String namespace = file.getNamespace();
            String name = file.getName();
            StringWriter writer = new StringWriter();

            if (item.isProtocol()) {
                String protocolName = name;
                List<Protocol.Message> messages = new ArrayList<>();
                if (file.getMethods() != null) {
                    for (MdMethod method : file.getMethods()) {
                        Protocol.Message msg = visitor.createProtocolMessage(method, namespace);
                        if (msg != null) {
                            messages.add(msg);
                        }
                    }
                }
                // Protocol Schema (for annotations)
                Schema protocolSchema = Schema.create(Schema.Type.NULL);
                List<Schema> subSchemas = new ArrayList<>();
                if (null != item.getChildren()) {
                    for (MdIdlFormat.OutputItem subItem : item.getChildren()) {
                        MetadataFinder.findAll(blueprint, CommonFilters.byAssetType(subItem.getAsset()))
                                .forEach(metadata -> {
                                    MdFile mdFile = (MdFile) metadata;
                                    Schema subSchema = visitor.visit(mdFile, null);
                                    if (null != subSchema) {
                                        subSchemas.add(subSchema);
                                    }
                                });
                    }
                }
                visitor.addAnnotationProperties(file, protocolSchema);
                IdlUtils.writeIdlProtocol(writer, protocolSchema, namespace, protocolName, subSchemas, messages);
            } else {
                Schema recordSchema = visitor.visit(file, null);
                IdlUtils.writeIdlSchema(writer, recordSchema);
            }
            return writer.toString();
        } catch (Exception e) {
            return "// Error generating IDL for " + file.getName() + ": " + e.getMessage();
        }
    }
}
