package io.matrix.ide.plugin.idea.anaction.annotation.group;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.idea.anaction.annotation.TagAnnotationAction;
import io.matrix.ide.plugin.idea.anaction.annotation.TagZsmpModelAction;
import org.jetbrains.annotations.NotNull;

public class TagZsmpModelGroupAction extends TagZsmpModelAction {

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        TagAnnotationAction.TagAnnotationRunnable runnable = createRunnable(evt, project, getPackageFiles(evt, project));
        if (runnable != null) {
            WriteCommandAction.runWriteCommandAction(project, runnable);
        }
    }
}
