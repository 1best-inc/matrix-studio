package io.matrix.ide.plugin.idea.anaction;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.DefaultActionGroup;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiJavaFile;
import org.jetbrains.annotations.NotNull;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @description 描述
 */
public class MatrixProjectActionGroup extends DefaultActionGroup implements DumbAware {

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        final Project project = e.getProject();
        final boolean shouldShow = e.getData(CommonDataKeys.PSI_FILE) instanceof PsiJavaFile && project != null;
        e.getPresentation().setEnabledAndVisible(shouldShow);
    }
}

