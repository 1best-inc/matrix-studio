package io.matrix.ide.plugin.idea.anaction.design;

import io.matrix.model.MdKind;

import java.util.Collections;
import java.util.List;

public enum ActionTarget {
    JAVA_DOMAIN_OBJECT("Java", List.of(MdKind.DOMAIN_OBJECT)),
    JAVA_DTO("Java", List.of(MdKind.DOMAIN_OBJECT, MdKind.STRUCTURE_OBJECT)),
    IDL_DOMAIN_OBJECT("Avdl", List.of(MdKind.DOMAIN_OBJECT)),
    NOT_SUPPORTED(null, Collections.emptyList());

    private final String fileType;
    private final List<MdKind> kinds;

    ActionTarget(String fileType, List<MdKind> kinds) {
        this.fileType = fileType;
        this.kinds = kinds;
    }

    public String getFileType() {
        return fileType;
    }

    public boolean isJava() {
        return fileType.equals("Java");
    }

    public boolean isAvdl() {
        return fileType.equals("Avdl");
    }

    public List<MdKind> getKinds() {
        return kinds;
    }

    public static ActionTarget of(String actionTarget) {
        for (ActionTarget target : values()) {
            if (target.name().equals(actionTarget)) {
                return target;
            }
        }
        return NOT_SUPPORTED;
    }
}
