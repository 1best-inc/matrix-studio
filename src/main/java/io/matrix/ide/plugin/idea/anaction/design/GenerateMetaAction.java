package io.matrix.ide.plugin.idea.anaction.design;

import com.intellij.openapi.project.Project;
import io.matrix.model.MdBlueprint;
import io.matrix.model.Metadata;
import io.matrix.model.archetype.MdAction;

public class GenerateMetaAction extends BaseArchetypeAction {

    public GenerateMetaAction(MdAction action) {
        super(action);
    }

    @Override
    protected void execute(Project project, Metadata metadata, MdBlueprint blueprint) {
        if (blueprint == null && blueprint.isEmpty()) {
            return;
        }
    }
}
