package io.matrix.ide.plugin.domain.codegen.engine;

import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;
import io.matrix.model.MdBlueprint;
import io.matrix.model.file.MdFile;
import lombok.Data;

@Data
public class GenerationContext {
    private Project project;
    private MdBlueprint blueprint;
    private MdFile mdFile;
    private PsiFile psiFile;

    private GenerationContext() {
    }

    public static GenerationContext of(Project project, MdBlueprint blueprint, MdFile mdFile) {
        return of(project, blueprint, mdFile, null);
    }

    public static GenerationContext of(Project project, MdBlueprint blueprint, MdFile metadata, PsiFile psiFile) {
        GenerationContext context = new GenerationContext();
        context.setProject(project);
        context.setBlueprint(blueprint);
        context.setMdFile(metadata);
        context.setPsiFile(psiFile);
        return context;
    }
}
