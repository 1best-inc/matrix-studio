package io.matrix.ide.plugin.idea.anaction.design;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiFile;
import io.matrix.ide.plugin.domain.codegen.CodeGenerateService;
import io.matrix.ide.plugin.domain.project.MtProjectService;
import io.matrix.ide.plugin.idea.anaction.BaseMatrixAction;
import io.matrix.idl.parser.MdModelParser;
import io.matrix.idl.parser.MdParseListener;
import io.matrix.model.MdBlueprint;
import io.matrix.model.file.MdFile;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class GenerateByIdlAction extends BaseMatrixAction {
    private static final Logger LOG = Logger.getInstance(GenerateByIdlAction.class);

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        PsiFile psiFile = evt.getData(CommonDataKeys.PSI_FILE);

        VirtualFile file = psiFile.getVirtualFile();
        MdModelParser parser = new MdModelParser();
        MdParseListener listener = MdParseListener.of();
        try {
            MdBlueprint blueprint = parser.parseFile(file.getPath(), listener);
            if (blueprint == null) {
                return;
            }
            MtProjectService projectService = project.getService(MtProjectService.class);
            projectService.setBlueprint(blueprint);
            generateCode(project, blueprint);
        } catch (Exception e) {
            LOG.error("Error parsing IDL file: " + file.getPath(), e);
        }
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        super.update(e);
        PsiFile psiFile = e.getData(CommonDataKeys.PSI_FILE);
        e.getPresentation().setVisible(psiFile.getName().endsWith(".avdl"));
    }

    private void generateCode(Project project, MdBlueprint blueprint) {
        if (blueprint == null && blueprint.isEmpty()) {
            return;
        }
        List<MdFile> mdFiles = blueprint.getAllFiles();
        CodeGenerateService codeGenService = project.getService(CodeGenerateService.class);
        codeGenService.generate(mdFiles);
    }
}