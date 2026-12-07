package io.matrix.ide.plugin.idea.anaction.metadata;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.DataKey;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.LocalFileSystem;
import io.matrix.ide.plugin.domain.codescan.CodeScanService;
import io.matrix.ide.plugin.domain.metadata.MtMetadataCaches;
import org.jetbrains.annotations.NotNull;

public class RefreshModelAction extends AnAction {
    public static final DataKey<String> MODE_KEY = DataKey.create("MATRIX_REFRESH_MODE");

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project == null) return;
        String mode = MODE_KEY.getData(e.getDataContext());
        if ("cloud".equalsIgnoreCase(mode)) {
            LocalFileSystem.getInstance().refreshAndFindFileByPath(project.getBasePath() + "/design/cloud");
            MtMetadataCaches caches = project.getService(MtMetadataCaches.class);
            caches.loadCloudFromDesignDir();
        } else {
            LocalFileSystem.getInstance().refreshAndFindFileByPath(project.getBasePath() + "/design/local");
            CodeScanService scanService = project.getService(CodeScanService.class);
            scanService.loadLocalFromDesignDir();
        }
    }
}
