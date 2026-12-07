package io.matrix.model;

import io.matrix.model.archetype.MdArchetype;
import io.matrix.model.archetype.MdArchetypeElement;
import io.matrix.model.archetype.MdSchema;
import io.matrix.model.context.MdBoundedContext;
import io.matrix.model.context.MdContextMap;
import io.matrix.model.file.MdFile;
import io.matrix.model.frontend.MdFeature;
import io.matrix.model.module.MdModule;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.*;

@Data
@EqualsAndHashCode(callSuper = false)
public class MdBlueprint extends MdArchetypeElement {
    private MdArchetype archetype;
    private String namespace;
    private Map<String, MdBoundedContext> boundedContextMap;
    private MdContextMap contextMap;
    private Map<String, MdFeature> featureMap;

    @Override
    public MdKind getKind() {
        return MdKind.BLUEPRINT;
    }

    public void addBoundedContext(MdBoundedContext boundedContext) {
        if (this.boundedContextMap == null) {
            this.boundedContextMap = new HashMap<>();
        }
        this.boundedContextMap.put(boundedContext.getName(), boundedContext);
    }

    public boolean isEmpty() {
        return boundedContextMap == null || boundedContextMap.isEmpty();
    }

    public List<MdFile> getAllFiles() {
        List<MdFile> result = new ArrayList<>();
        boundedContextMap.values().forEach(boundedContext -> {
            result.addAll(boundedContext.getFiles());
        });
        return result;
    }

    public List<MdFeature> getAllFeatures() {
        if (featureMap == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(featureMap.values());
    }

    @Override
    public void afterAttributesSet() {
        if (boundedContextMap == null || archetype == null) {
            return;
        }
        archetype.afterAttributesSet();
        boundedContextMap.values().forEach(boundedContext -> {
            boundedContext.getFiles().forEach(file -> {
                file.putExtAttr("basePackage", getNamespace());
//                file.putExtAttr("fileLanguage", archetype.getFileLanguage(file.getAssetType()));
                file.setModule(buildModule(file));
                file.setNamespace(buildPackage(file));
            });
        });
    }

    public void resetBasePackage(String basePackage) {
        if (StringExt.isBlank(basePackage)) {
            return;
        }
        if (boundedContextMap == null || archetype == null) {
            return;
        }
        setNamespace(basePackage);
        boundedContextMap.values().forEach(boundedContext -> {
            boundedContext.getFiles().forEach(file -> {
                file.putExtAttr("basePackage", basePackage);
                file.setNamespace(buildPackage(file));
            });
        });
    }

    public Collection<MdBoundedContext> getBoundedContexts() {
        if (boundedContextMap == null) {
            return Collections.emptyList();
        }
        return boundedContextMap.values();
    }

    private String buildPackage(MdFile mdFile) {
        return archetype.buildFilePackage(getNamespace(), mdFile.getAssetType());
    }

    private MdModule buildModule(MdFile mdFile) {
        if (mdFile == null) {
            return null;
        }
        MdModule result = archetype.getModule4File(mdFile);
        if (result == null) {
            throw new RuntimeException("Can't find module for file: " + mdFile.getName());
        }
        return result;
    }

    public Collection<MdSchema> getAllSchemas() {
        return archetype.getAllSchemas();
    }

    public void addFeature(MdFeature mdFeature) {
        if (this.featureMap == null) {
            this.featureMap = new HashMap<>();
        }
        this.featureMap.put(mdFeature.getName(), mdFeature);
    }

    @Override
    public <R, A> R accept(GenericVisitor<R, A> v, A arg) {
        return v.visit(this, arg);
    }

    @Override
    public <A> void accept(VoidVisitor<A> v, A arg) {
        v.visit(this, arg);
    }

    public static MdBlueprint of(Collection<MdFile> mdFiles) {
        MdBlueprint blueprint = new MdBlueprint();
        MdBoundedContext defaultContext = new MdBoundedContext();
        defaultContext.setName("default");
        // 将所有MdFile添加到BoundedContext中
        for (MdFile mdFile : mdFiles) {
            defaultContext.addFile(mdFile);
        }
        blueprint.addBoundedContext(defaultContext);
        return blueprint;
    }
}
