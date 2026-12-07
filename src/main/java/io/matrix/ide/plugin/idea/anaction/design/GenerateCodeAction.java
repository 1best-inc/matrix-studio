package io.matrix.ide.plugin.idea.anaction.design;

import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.domain.codegen.CodeGenerateService;
import io.matrix.model.MdBlueprint;
import io.matrix.model.Metadata;
import io.matrix.model.archetype.MdAction;
import io.matrix.model.file.MdFile;

import java.util.List;

public class GenerateCodeAction extends BaseArchetypeAction {

    public GenerateCodeAction(MdAction action) {
        super(action);
    }

    @Override
    protected void execute(Project project, Metadata metadata, MdBlueprint blueprint) {
        if (blueprint == null && blueprint.isEmpty()) {
            return;
        }
        List<MdFile> mdFiles = blueprint.getAllFiles();
        CodeGenerateService codeGenService = project.getService(CodeGenerateService.class);
        codeGenService.generate(mdFiles);
    }
}
