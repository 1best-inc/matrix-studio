package io.matrix.ide.plugin.idea;

import com.intellij.ide.plugins.IdeaPluginDescriptor;
import com.intellij.ide.plugins.PluginManagerCore;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.extensions.PluginId;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.*;
import com.intellij.openapi.wm.impl.status.widget.StatusBarWidgetsManager;
import io.matrix.ide.plugin.MatrixBundle;
import io.matrix.ide.plugin.MatrixIcons;
import io.matrix.ide.plugin.domain.common.MtContextService;
import io.matrix.ide.plugin.idea.statusbar.MatrixWidgetFactory;
import io.matrix.ide.plugin.idea.toolwindow.MatrixWindowFactory;
import io.matrix.ide.plugin.idea.toolwindow.appconfig.MainWindowFactory;
import io.matrix.ide.plugin.util.ThreadUtil;
import org.jetbrains.annotations.Nls;

import java.util.function.Supplier;

@Service({Service.Level.PROJECT})
public final class MatrixProject implements Disposable {
    private final Project project;

    public MatrixProject(Project project) {
        this.project = project;
    }

    public Project getProject() {
        return this.project;
    }

    @Override
    public void dispose() {

    }

    public PluginId getPluginId() {
        return PluginId.getId("io.matrix.idea.plugin");
    }

    public String getPluginVersion() {
        PluginId pluginId = this.getPluginId();
        IdeaPluginDescriptor descriptor = PluginManagerCore.getPlugin(pluginId);
        return descriptor.getVersion();
    }

    public static MatrixProject getInstance(Project project) {
        MatrixProject matrixProject = project.getService(MatrixProject.class);
        if (matrixProject == null) {
            throw new IllegalStateException("Project service is not available");
        } else {
            return matrixProject;
        }
    }

    public void updateUi() {
        updateWidget(this.project);
        ThreadUtil.invokeLater(() -> {
            updateToolWindow(this.project);
        });
    }

    public void updateWidget(Project project) {
        if (project == null) {
            return;
        }
        StatusBarWidgetsManager widgetsManager = project.getService(StatusBarWidgetsManager.class);
        if (widgetsManager == null) {
            throw new IllegalStateException("Project service is not available");
        }
        widgetsManager.updateWidget(MatrixWidgetFactory.class);
        if (WindowManager.getInstance().getStatusBar(project) != null) {
            WindowManager.getInstance().getStatusBar(project).updateWidget("Matrix");
        } else {
            WindowManager.getInstance().getStatusBar(project);
        }
    }

    public void updateToolWindow(Project project) {
        if (project == null) {
            return;
        }
        MtContextService contextService = project.getService(MtContextService.class);
        if (contextService == null) {
            throw new IllegalStateException("Project service is not available");
        }
        if (contextService.isMatrixEnable()) {
            ToolWindow metaWindow = ToolWindowManager.getInstance(project).getToolWindow("Matrix Metadata");
            if (metaWindow == null) {
                registerScanWindow(project);
            }
            ToolWindow mainWindow = ToolWindowManager.Companion.getInstance(project).getToolWindow("Matrix Main");
            if (mainWindow == null) {
                registerMainWindow(project);
            }
        } else {
            unRegisterScanWindow(project);
            unRegisterMainWindow(project);
        }
    }

    public void registerMainWindow(Project project) {
        if (project == null) {
            return;
        }
        Supplier<@Nls String> title = MatrixBundle.messagePointer("toolWindow.main.platform.name");
        RegisterToolWindowTask task = new RegisterToolWindowTask("Matrix Main", ToolWindowAnchor.BOTTOM, null, false, false, false, true, new MainWindowFactory(), MatrixIcons.Matrix_12, title);
        ToolWindowManager.getInstance(project).registerToolWindow(task);
    }

    public void unRegisterMainWindow(Project project) {
        if (project == null) {
            return;
        }
        ToolWindowManager.getInstance(project).unregisterToolWindow("Matrix Main");
    }

    public void unRegisterScanWindow(Project project) {
        if (project == null) {
            return;
        }
        ToolWindowManager.getInstance(project).unregisterToolWindow("Matrix Scan");
    }

    public void unRegisterMetadataWindow(Project project) {
        if (project == null) {
            return;
        }
        ToolWindowManager.getInstance(project).unregisterToolWindow("Matrix Metadata");
    }

    public void registerMetadataWindow(Project project) {
        if (project == null) {
            return;
        }
        Supplier<@Nls String> title = MatrixBundle.messagePointer("toolWindow.meta.platform.name");
        RegisterToolWindowTask task = new RegisterToolWindowTask("Matrix Metadata", ToolWindowAnchor.RIGHT, null, false, false, false, true, new MatrixWindowFactory(), MatrixIcons.Matrix_12, title);
        ToolWindowManager.getInstance(project).registerToolWindow(task);
    }

    public void registerScanWindow(Project project) {
        if (project == null) {
            return;
        }
        Supplier<@Nls String> title = MatrixBundle.messagePointer("toolWindow.scan.platform.name");
        RegisterToolWindowTask task = new RegisterToolWindowTask("Matrix Metadata", ToolWindowAnchor.RIGHT, null, false, false, false, true, new MatrixWindowFactory(), MatrixIcons.Matrix_12, title);
        ToolWindowManager.getInstance(project).registerToolWindow(task);
    }
}
