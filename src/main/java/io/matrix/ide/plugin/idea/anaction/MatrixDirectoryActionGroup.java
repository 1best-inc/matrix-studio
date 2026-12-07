package io.matrix.ide.plugin.idea.anaction;

import com.intellij.ide.projectView.impl.nodes.PsiDirectoryNode;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.DataKey;
import com.intellij.openapi.actionSystem.DefaultActionGroup;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDirectory;
import org.jetbrains.annotations.NotNull;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @description 描述
 */
public class MatrixDirectoryActionGroup extends DefaultActionGroup implements DumbAware {

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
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

