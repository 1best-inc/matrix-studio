package io.matrix.ide.plugin.idea.anaction.design;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiFile;
import io.matrix.ide.plugin.domain.config.CustomConfigService;
import io.matrix.ide.plugin.domain.metadata.MtArchetypeService;
import io.matrix.ide.plugin.domain.project.MtProjectService;
import io.matrix.ide.plugin.idea.anaction.BaseMatrixAction;
import io.matrix.ide.plugin.util.FilesUtil;
import io.matrix.model.archetype.MdArchetype;
import io.matrix.plugin.domain.config.ConfigFileUtil;
import org.jetbrains.annotations.NotNull;

public class LoadArchetypeAction extends BaseMatrixAction {
    private static final Logger LOG = Logger.getInstance(LoadArchetypeAction.class);

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        PsiFile psiFile = evt.getData(CommonDataKeys.PSI_FILE);
        VirtualFile file = psiFile.getVirtualFile();
        try {
            String archContent = FilesUtil.readUtf8Str(file.getPath());

            // 1. Register to Global Service (Clean Copy)
            MdArchetype globalArchetype = ConfigFileUtil.parseYaml(archContent, MdArchetype.class);
            ApplicationManager.getApplication().getService(MtArchetypeService.class).addArchetype(globalArchetype);

            // 2. Apply to Current Project
            MdArchetype archetype = ConfigFileUtil.parseYaml(archContent, MdArchetype.class);
            CustomConfigService configService = project.getService(CustomConfigService.class);
            archetype.setProjectRoot(configService.getProjectRoot());
            MtProjectService projectService = project.getService(MtProjectService.class);
            projectService.setArchetype(archetype);
        } catch (Exception e) {
            LOG.error("Error parsing MDA file: " + file.getPath(), e);
        }
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        super.update(e);
        PsiFile psiFile = e.getData(CommonDataKeys.PSI_FILE);
        e.getPresentation().setEnabledAndVisible(psiFile != null && psiFile.getName() != null);
        e.getPresentation().setVisible(psiFile != null && psiFile.getName().equalsIgnoreCase("archetype.yaml"));
    }
}