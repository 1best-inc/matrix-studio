package io.matrix.ide.plugin.idea.anaction.annotation.group;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.idea.anaction.annotation.TagApplicationServiceAction;
import org.jetbrains.annotations.NotNull;

public class TagApplicationServiceGroupAction extends TagApplicationServiceAction {

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        TagAnnotationRunnable runnable = createRunnable(evt, project, getPackageFiles(evt, project));
        if (runnable != null) {
            WriteCommandAction.runWriteCommandAction(project, runnable);
        }
    }
}
