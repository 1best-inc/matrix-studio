package io.matrix.ide.plugin.idea.anaction.design;

import com.intellij.openapi.actionSystem.AnAction;
import io.matrix.model.archetype.MdAction;

public enum ActionType {
    GENERATE_META("MatrixMdaGenMetaGroup"),
    GENERATE_CODE("MatrixMdaGenCodeGroup"),
    NOT_SUPPORTED(null),;

    private final String groupId;

    ActionType(String groupId) {
        this.groupId = groupId;
    }

    public String getGroupId() {
        return groupId;
    }

    public AnAction createAction(MdAction action) {
        switch (this) {
            case GENERATE_META:
                return new GenerateMetaAction(action);
            case GENERATE_CODE:
                return new GenerateCodeAction(action);
        }
        return null;
    }

    public boolean isSupport() {
        return groupId != null;
    }

    public static ActionType of(String actionType) {
        for (ActionType type : ActionType.values()) {
            if (type.name().equalsIgnoreCase(actionType)) {
                return type;
            }
        }
        return NOT_SUPPORTED;
    }
}
