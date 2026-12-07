package io.matrix.model.filter;

import io.matrix.model.MdBlueprint;
import io.matrix.model.MdKind;
import io.matrix.model.MdKindGroup;
import io.matrix.model.Metadata;
import io.matrix.model.archetype.MdAction;
import io.matrix.model.archetype.MdArchetype;
import io.matrix.model.archetype.MdFileType;
import io.matrix.model.archetype.MdLayer;
import io.matrix.model.context.MdBoundedContext;
import io.matrix.model.element.MdField;
import io.matrix.model.element.MdMethod;
import io.matrix.model.file.MdFile;
import lombok.Data;

@Data
public class FilterContext {
    private final MdKind kind;
    private final boolean findFirst;
    private MdBlueprint blueprint;
    private MdArchetype archetype;
    private MdAction action;
    private MdFileType component;
    private MdLayer layer;
    private MdBoundedContext boundedContext;
    private MdFile file;
    private MdMethod method;
    private MdField field;

    public void set(Metadata metadata) {
        MdKind mdKind = metadata.getKind();
        if (mdKind.getGroup() == MdKindGroup.FILE) {
            file = (MdFile) metadata;
        } else if(mdKind == MdKind.ARCHETYPE) {
            archetype = (MdArchetype) metadata;
        } else if (mdKind == MdKind.BLUEPRINT) {  // 添加Blueprint处理
            blueprint = (MdBlueprint) metadata;
        } else if (mdKind == MdKind.FIELD) {
            field = (MdField) metadata;
        } else if (mdKind == MdKind.METHOD) {
            method = (MdMethod) metadata;
        } else if (mdKind == MdKind.ARCH_ACTION) {
            action = (MdAction) metadata;
        } else if (mdKind == MdKind.ARCH_ASSET) {
            component = (MdFileType) metadata;
        } else if (mdKind == MdKind.ARCH_LAYER) {
            layer = (MdLayer) metadata;
        } else if (mdKind == MdKind.ARCH_BOUNDED_CONTEXT) {
            boundedContext = (MdBoundedContext) metadata;
        }
    }

    private FilterContext(MdKind kind, boolean findFirst) {
        this.kind = kind;
        this.findFirst = findFirst;
    }

    public static FilterContext findFirst(MdKind kind) {
        return new FilterContext(kind, true);
    }

    public static FilterContext findAll(MdKind kind) {
        return new FilterContext(kind, false);
    }
}
