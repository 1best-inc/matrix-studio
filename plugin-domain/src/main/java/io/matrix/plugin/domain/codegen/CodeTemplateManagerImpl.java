package io.matrix.plugin.domain.codegen;

import io.matrix.plugin.domain.ArchPattern;
import io.matrix.model.MdKind;
import io.matrix.model.file.MdCompileUnit;
import io.matrix.model.file.MdFile;

public abstract class CodeTemplateManagerImpl implements CodeTemplateManager {

    public String getTemplateName(ArchPattern pattern, MdKind kind, MdFile mdFile) {
        if (!isSupport(pattern, kind)) {
            throw new IllegalArgumentException("不支持的模型类型");
        }
        switch (kind) {
            case CUSTOM_OBJECT:
                if (mdFile instanceof MdCompileUnit mdCompileUnit) {
                    String assetType = mdCompileUnit.getAssetType();
                    if (assetType.equals("DATABASE_MAPPER") || assetType.equals("ENTITY_MANAGER")) {
                        return String.format("%s %s_%s", pattern.getCode(), assetType, getDalLibrarySuffix(pattern));
                    }
                    return String.format("%s %s", pattern.getCode(), assetType);
                }
                return null;
            case DATA_MODEL:
                return String.format("%s %s_%s", pattern.getCode(), kind.name(), getDalLibrarySuffix(pattern));
            default:
                return String.format("%s %s", pattern.getCode(), kind.name());
        }
    }

    protected abstract String getDalLibrarySuffix(ArchPattern pattern);

    protected abstract boolean isSupport(ArchPattern pattern, MdKind kind);
}
