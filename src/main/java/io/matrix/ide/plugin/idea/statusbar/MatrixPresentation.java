package io.matrix.ide.plugin.idea.statusbar;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.popup.ListPopup;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.wm.StatusBar;
import com.intellij.openapi.wm.StatusBarWidget;
import com.intellij.util.Consumer;
import io.matrix.ide.plugin.MatrixBundle;
import io.matrix.ide.plugin.MatrixIcons;

import javax.swing.*;
import java.awt.event.MouseEvent;

public class MatrixPresentation implements StatusBarWidget.MultipleTextValuesPresentation, StatusBarWidget.Multiframe {
    private final StatusBar statusBar;
    private final Project project;
    private final Disposable widget;

    public MatrixPresentation(StatusBar statusBar, Project project, Disposable widget) {
        this.statusBar = statusBar;
        this.project = project;
        this.widget = widget;
    }

    public ListPopup getPopupStep() {
        return null;
    }

    public String getSelectedValue() {
        return MatrixBundle.message("name", new Object[0]);
    }

    public Icon getIcon() {
        return MatrixIcons.Matrix_12;
    }

    public String getTooltipText() {
        return "Matrix 项目相关配置存在异常";
    }

    public Consumer<MouseEvent> getClickConsumer() {
        return mouseEvent -> this.statusBar.updateWidget("BizWorks");
    }

    public StatusBarWidget copy() {
        return new MatrixWidget(this.project);
    }

    public String ID() {
        return "Matrix";
    }

    public void install(StatusBar statusBar) {
    }

    public void dispose() {
        Disposer.dispose(this.widget);
    }
}
