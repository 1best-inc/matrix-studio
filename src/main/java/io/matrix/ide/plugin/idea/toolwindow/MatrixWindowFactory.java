package io.matrix.ide.plugin.idea.toolwindow;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.content.*;
import io.matrix.ide.plugin.idea.toolwindow.cloud.CloudModelWindow;
import io.matrix.ide.plugin.idea.toolwindow.local.LocalModelWindow;
import org.jetbrains.annotations.NotNull;
import ru.dsudomoin.claudecodegui.ui.toolwindow.ClaudeToolWindowFactory;

public class MatrixWindowFactory implements ToolWindowFactory {
    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        LocalModelWindow localModelWindow = new LocalModelWindow(project, toolWindow);
        Content content1 = ContentFactory.getInstance().createContent(localModelWindow.getComponent(), "本地模型", false);
        toolWindow.getContentManager().addContent(content1);
        CloudModelWindow cloudModelWindow = new CloudModelWindow(project, toolWindow);
        Content content2 = ContentFactory.getInstance().createContent(cloudModelWindow.getComponent(), "云端模型", false);
        toolWindow.getContentManager().addContent(content2);
        toolWindow.getContentManager().addContentManagerListener(new ContentManagerListener() {
            @Override
            public void selectionChanged(ContentManagerEvent event) {
                if (event == null || event.getContent() == null) {
                    return;
                }
                if (event.getContent().getComponent() == localModelWindow.getComponent()) {
                    localModelWindow.ensureLoadedOnShow();
                } else if (event.getContent().getComponent() == cloudModelWindow.getComponent()) {
                    cloudModelWindow.ensureLoadedOnShow();
                }
            }
        });

        ContentManager cm = toolWindow.getContentManager();
        Content selected = cm.getSelectedContent();
        if (selected == null) {
            cm.setSelectedContent(content1);
            selected = content1;
        }
        if (selected.getComponent() == localModelWindow.getComponent()) {
            localModelWindow.ensureLoadedOnShow();
        } else if (selected.getComponent() == cloudModelWindow.getComponent()) {
            cloudModelWindow.ensureLoadedOnShow();
        }
        ClaudeToolWindowFactory ctwf = new ClaudeToolWindowFactory();
        ctwf.createToolWindowContent(project, toolWindow);
    }
}
