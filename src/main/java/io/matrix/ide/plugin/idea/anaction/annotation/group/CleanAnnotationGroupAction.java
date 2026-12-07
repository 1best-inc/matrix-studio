package io.matrix.ide.plugin.idea.anaction.annotation.group;

import com.intellij.ide.projectView.impl.nodes.PsiDirectoryNode;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.DataKey;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDirectory;
import io.matrix.ide.plugin.idea.anaction.annotation.CleanAnnotationAction;
import org.jetbrains.annotations.NotNull;

public class CleanAnnotationGroupAction extends CleanAnnotationAction {

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        CleanAnnotationRunnable runnable = createRunnable(evt, project, getPackageFiles(evt, project));
        if (runnable != null) {
            WriteCommandAction.runWriteCommandAction(project, runnable);
        }
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        final Project project = e.getProject();
        if (project == null) {
            e.getPresentation().setEnabledAndVisible(false);
            return;
        }
        final boolean shouldShow = getDirectory(e) != null;
        e.getPresentation().setEnabledAndVisible(shouldShow);
    }

    private PsiDirectory getDirectory(AnActionEvent evt) {
        Object[] selectedItems = evt.getData(DataKey.create("selectedItems"));
        if (null == selectedItems || selectedItems.length == 0) {
            return null;
        }
        if (selectedItems[0] instanceof PsiDirectoryNode node) {
            return node.getValue();
        }
        return null;
    }
}
