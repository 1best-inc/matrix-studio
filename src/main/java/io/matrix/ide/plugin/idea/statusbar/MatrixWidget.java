package io.matrix.ide.plugin.idea.statusbar;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.StatusBar;
import com.intellij.openapi.wm.StatusBarWidget;
import com.intellij.openapi.wm.WindowManager;
import org.jetbrains.annotations.NotNull;

public class MatrixWidget implements StatusBarWidget {
    public static final String ID = "Matrix";
    private final StatusBar statusBar;
    private final Project project;

    public MatrixWidget(Project project) {
        this.statusBar = WindowManager.getInstance().getStatusBar(project);
        this.project = project;
    }
    @Override
    public @NotNull String ID() {
        return ID;
    }

    public StatusBarWidget.WidgetPresentation getPresentation() {
        return new MatrixPresentation(statusBar, project, this);
    }

    @Override
    public void install(@NotNull StatusBar statusBar) {
        statusBar.addWidget(this);
    }

    private void continuousMatrixWidgetUpdate(StatusBar statusBar) {
        statusBar.updateWidget(ID);
    }

    @Override
    public void dispose() {
    }
}
