package io.matrix.codegen.helper;

import io.matrix.avro.Schema;
import io.matrix.codegen.GenerateSetting;
import io.matrix.codegen.Generator;
import io.matrix.codegen.loader.ExtensionUtil;
import io.matrix.idl.convert.MdModelConvertor;
import io.matrix.idl.convert.Result;
import io.matrix.idl.parser.MdModelParser;
import io.matrix.model.MdBlueprint;
import io.matrix.model.MdKind;
import io.matrix.model.Metadata;
import io.matrix.model.archetype.MdArchetype;
import io.matrix.model.archetype.MdFileType;
import io.matrix.model.archetype.MdSchema;
import io.matrix.model.archetype.MdTemplate;
import io.matrix.model.file.MdFile;
import io.matrix.model.filter.CommonFilters;
import io.matrix.model.filter.MetadataFinder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class GenerateHelper {

    public static List<? extends Metadata> allAggregates(MdBlueprint blueprint) {
        return MetadataFinder.findAll(blueprint, MdKind.DOMAIN_OBJECT, CommonFilters.byAggregateRoot());
    }

    public static MdTemplate getTemplate(MdArchetype archetype, MdFile file) {
        String assetType = file.getAssetType();
        MdFileType fileType = archetype.getFileType(assetType);
        return archetype.getTemplate(fileType.getTemplateRef());
    }

    public static Generator getGenerator(GenerateSetting setting) {
        String extension = setting.getExtension(Generator.EXTENSION_KEY, "default");
        Generator generator = ExtensionUtil.load(Generator.class, extension);
        generator.setSetting(setting);
        return generator;
    }

    public static Schema[] getSchemas(MdBlueprint blueprint) {
        List<Schema> schemaList = new ArrayList<>();
        Collection<Schema> schemas = MdModelParser.getSchemas(blueprint);
        if (schemas == null) {
            MdModelConvertor convertor = new MdModelConvertor();
            Result result = convertor.convert(blueprint);
            schemas = result.getElementsByType(Schema.class);
        }
        if (schemas != null) {
            schemaList.addAll(schemas);
        }

        Collection<MdSchema> allSchemas = blueprint.getAllSchemas();
        if (allSchemas != null) {
            allSchemas.forEach(mdSchema -> {
                if (mdSchema == null) {
                    return;
                }
                String namespace = mdSchema.getNamespace();
                String name = mdSchema.getName();
                String description = mdSchema.getDescription();
                boolean isError = mdSchema.isError();
                Schema record = Schema.createRecord(name, description, namespace, isError, Collections.emptyList());
                schemaList.add(record);
            });
        }
        return schemaList.toArray(new Schema[0]);
    }
}
