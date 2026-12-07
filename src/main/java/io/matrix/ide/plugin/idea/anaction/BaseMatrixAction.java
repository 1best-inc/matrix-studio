package io.matrix.ide.plugin.idea.anaction;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

public abstract class BaseMatrixAction extends AnAction implements DumbAware {

    public BaseMatrixAction() {
    }

    public BaseMatrixAction(@Nullable Icon icon) {
        super(icon);
    }

    public BaseMatrixAction(@Nullable String text) {
        super(text);
    }

    public BaseMatrixAction(@Nullable String text, @Nullable String description, @Nullable Icon icon) {
        super(text, description, icon);
    }

    @Override
    public final void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project != null && !DumbService.isDumb(project)) {
            this.doAction(e, project);
        }
    }

    public abstract void doAction(@NotNull AnActionEvent evt, @NotNull Project project);

    @NotNull
    public ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        e.getPresentation().setEnabled(project != null && !DumbService.isDumb(project));
    }
}
