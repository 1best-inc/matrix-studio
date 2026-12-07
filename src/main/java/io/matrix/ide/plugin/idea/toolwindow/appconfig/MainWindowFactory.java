package io.matrix.ide.plugin.idea.toolwindow.appconfig;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.content.*;
import org.jetbrains.annotations.NotNull;

public class MainWindowFactory implements ToolWindowFactory {

    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        ConfigWindow configWindow = new ConfigWindow(project, toolWindow);
        Content configContent = ContentFactory.getInstance().createContent(configWindow.getComponent(), "配置管理", false);
        ContentManager contentManager = toolWindow.getContentManager();
        contentManager.addContent(configContent);
        contentManager.addContentManagerListener(new MainWindowContentManagerListener(project));
    }

    static class MainWindowContentManagerListener implements ContentManagerListener {
        public MainWindowContentManagerListener(@NotNull Project project) {

        }

        public void selectionChanged(@NotNull ContentManagerEvent event) {

        }
    }
}
