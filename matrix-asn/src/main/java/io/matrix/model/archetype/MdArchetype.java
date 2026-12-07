package io.matrix.model.archetype;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.matrix.model.MdKind;
import io.matrix.model.file.MdFile;
import io.matrix.model.module.MdModule;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class MdArchetype extends MdArchetypeElement {
    private static final String KEY_PROJECT_ROOT = "projectRoot";
    // 项目初始化
    private MdProjectInit projectInit;
    // IDL输出格式
    private MdIdlFormat idlFormat;
    @JsonIgnore
    private Map<String, MdFileType> fileTypes;
    @JsonIgnore
    private Map<String, MdLayer> layerMap;
    @JsonIgnore
    private Map<String, MdAction> actionMap;
    @JsonIgnore
    private Map<String, MdSchema> schemaMap;
    @JsonIgnore
    private Map<String, MdConstraint> constraintMap;
    @JsonIgnore
    private Map<String, MdTemplate> templateMap;
    @JsonIgnore
    private Map<String, AssetData> assetMap = new HashMap<>();

    @JsonProperty("actions")
    public void setActionList(List<MdAction> actionList) {
        if (actionList != null) {
            this.actionMap = new HashMap<>();
            actionList.forEach(action -> this.actionMap.put(action.getName(), action));
        }
    }

    @JsonProperty("layers")
    public void setLayerList(List<MdLayer> layerList) {
        if (layerList != null) {
            this.layerMap = new HashMap<>();
            layerList.forEach(layer -> this.layerMap.put(layer.getName(), layer));
        }
    }

    @JsonProperty("fileTypes")
    public void setFileTypeList(List<MdFileType> fileTypeList) {
        if (fileTypeList != null) {
            this.fileTypes = new HashMap<>();
            fileTypeList.forEach(ft -> this.fileTypes.put(ft.getType(), ft));
        }
    }

    @JsonProperty("schemas")
    public void setSchemaList(List<MdSchema> schemaList) {
        if (schemaList != null) {
            this.schemaMap = new HashMap<>();
            schemaList.forEach(schema -> this.schemaMap.put(schema.getName(), schema));
        }
    }

    @JsonProperty("templates")
    public void setTemplateList(List<MdTemplate> templateList) {
        if (templateList != null) {
            this.templateMap = new HashMap<>();
            templateList.forEach(template -> this.templateMap.put(template.getName(), template));
        }
    }

    @Override
    public MdKind getKind() {
        return MdKind.ARCHETYPE;
    }

    public void setProjectRoot(String projectRoot) {
        putAttr(KEY_PROJECT_ROOT, projectRoot);
        this.afterAttributesSet();
    }

    @Override
    public void afterAttributesSet() {
        assetMap = new HashMap<>();
        String projectRoot = getAttr(KEY_PROJECT_ROOT);
        if (layerMap != null) {
            layerMap.values().forEach(layer -> {
                layer.setProjectRoot(projectRoot);
                layer.getFileTypes().forEach(asset -> {
                    assetMap.computeIfAbsent(asset, k -> new AssetData(layer, null));
                });
            });
        }

        if (fileTypes != null) {
            fileTypes.values().forEach(asset -> {
                assetMap.compute(asset.getTypeName(), (k, v) -> {
                    if (v == null) {
                        return new AssetData(null, asset);
                    } else {
                        v.fileType = asset;
                        return v;
                    }
                });
            });
        }
    }

    public MdFileType getFileType(String assetType) {
        AssetData assetData = assetMap.get(assetType);
        if (assetData == null) {
            return null;
        }
        return assetData.fileType;
    }

    public MdSchema getSchema(String name) {
        return schemaMap.get(name);
    }

    public Collection<MdSchema> getAllSchemas() {
        if (schemaMap == null) {
            return null;
        }
        return schemaMap.values();
    }

    public void addLayer(MdLayer layer) {
        if (layerMap == null) {
            layerMap = new HashMap<>();
        }
        layerMap.put(layer.getName(), layer);
    }

    public Collection<MdLayer> getAllLayers() {
        if (layerMap == null) {
            return null;
        }
        return layerMap.values();
    }

    public void addAction(MdAction action) {
        if (actionMap == null) {
            actionMap = new HashMap<>();
        }
        actionMap.put(action.getName(), action);
    }

    public Collection<MdAction> getAllActions() {
        if (actionMap == null) {
            return null;
        }
        return actionMap.values();
    }

    public MdAction getAction(String name) {
        if (actionMap == null) {
            return null;
        }
        return actionMap.get(name);
    }

    public void addTemplate(MdTemplate template) {
        if (templateMap == null) {
            templateMap = new HashMap<>();
        }
        templateMap.put(template.getName(), template);
    }

    public MdTemplate getTemplate(String name) {
        if (templateMap == null) {
            return null;
        }
        return templateMap.get(name);
    }

    public Collection<MdTemplate> getAllTemplates() {
        if (templateMap == null) {
            return null;
        }
        return templateMap.values();
    }

    public void addFileType(MdFileType asset) {
        if (fileTypes == null) {
            fileTypes = new HashMap<>();
        }
        fileTypes.put(asset.getType(), asset);
    }

    public Collection<MdSchema> getSchemas() {
        return schemaMap.values();
    }

    public Collection<MdTemplate> getTemplates() {
        return templateMap.values();
    }

    public Collection<MdFileType> getAllFileTypes() {
        if (fileTypes == null) {
            return null;
        }
        return fileTypes.values();
    }

    public String getFileLanguage(String assetType) {
        AssetData assetData = assetMap.get(assetType);
        if (assetData == null) {
            return null;
        }
        return assetData.getLanguage();
    }

    public String buildFilePackage(String basePackage, String assetType) {
        AssetData assetData = assetMap.get(assetType);
        if (assetData == null) {
            return null;
        }
        return assetData.toPackage(basePackage);
    }

    public MdModule fromModuleName(String module) {
        String projectRoot = getAttr(KEY_PROJECT_ROOT);
        String moduleName = String.format(module, projectRoot);
        MdModule mdModule = new MdModule();
        mdModule.setName(moduleName);
        mdModule.setDisplayName(moduleName);
        mdModule.setDescription(moduleName);
        return mdModule;
    }

    public MdModule buildAssetModule(String assetType) {
        AssetData assetData = assetMap.get(assetType);
        if (assetData == null) {
            return null;
        }
        return assetData.toModule();
    }

    public List<MdIdlFormat.OutputItem> getFirstFile() {
        if (idlFormat == null) {
            return null;
        }
        return idlFormat.getFirstFile();
    }

    public MdModule getModule4File(MdFile mdFile) {
        if (mdFile == null) {
            return null;
        }
        if (mdFile.getModule() != null) {
            return mdFile.getModule();
        }
        String layerName = mdFile.getPrimaryProperty("layer", null);
        MdModule module = null;
        if (null != layerName) {
            module = fromLayerName(layerName);
        }
        if (module == null) {
            module = buildAssetModule(mdFile.getAssetType());
        }
        mdFile.setModule(module);
        return module;
    }

    public MdModule fromLayerName(String layerName) {
        MdLayer mdLayer = layerMap.get(layerName);
        return fromLayer(mdLayer);
    }

    private static MdModule fromLayer(MdLayer layer) {
        MdModule module = new MdModule();
        module.setName(layer.getModule());
        module.setDisplayName(layer.getDisplayName());
        module.setDescription(layer.getDescription());
        return module;
    }

    public MdFileType getFileType(MdFile file) {
        return fileTypes.get(file.getAssetType());
    }

    @Override
    public <R, A> R accept(GenericVisitor<R, A> v, A arg) {
        return v.visit(this, arg);
    }

    @Override
    public <A> void accept(VoidVisitor<A> v, A arg) {
        v.visit(this, arg);
    }

    @Data
    @AllArgsConstructor
    static class AssetData {
        private MdLayer layer;
        private MdFileType fileType;

        public String toPackage(String basePackage) {
            return String.format(fileType.getPkgTemplate(), basePackage);
        }

        public MdModule toModule() {
            if (layer == null) {
                MdModule module = new MdModule();
                module.setName("");
                module.setDisplayName("项目根目录");
                module.setDescription("项目根目录");
                return module;
            }
            return fromLayer(layer);
        }

        public String getLanguage() {
            if (fileType == null) {
                return null;
            }
            return fileType.getLanguage();
        }
    }
}
