package io.matrix.ide.plugin.idea.statusbar;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.util.NlsContexts;
import com.intellij.openapi.wm.StatusBarWidget;
import com.intellij.openapi.wm.StatusBarWidgetFactory;
import io.matrix.ide.plugin.MatrixBundle;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;

public class MatrixWidgetFactory implements StatusBarWidgetFactory {
    @Override
    public @NotNull @NonNls String getId() {
        return "Matrix";
    }

    @Override
    public @NotNull @NlsContexts.ConfigurableName String getDisplayName() {
        return MatrixBundle.message("matrix.widget.name");
    }

    public boolean isAvailable(@NotNull Project project) {
        return true;
    }

    public StatusBarWidget createWidget(@NotNull Project project) {
        return new MatrixWidget(project);
    }

    public void disposeWidget(@NotNull StatusBarWidget widget) {
        Disposer.dispose(widget);
    }

    public boolean canBeEnabledOn(@NotNull StatusBarWidget widget) {
        return true;
    }
}
