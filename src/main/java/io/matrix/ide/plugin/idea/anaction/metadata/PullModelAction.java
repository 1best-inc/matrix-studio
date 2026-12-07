package io.matrix.ide.plugin.idea.anaction.metadata;

import cn.hutool.core.util.StrUtil;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.MatrixBundle;
import io.matrix.ide.plugin.domain.asset.MtAssetService;
import io.matrix.ide.plugin.domain.common.MtContextService;
import io.matrix.ide.plugin.domain.config.CustomConfigService;
import io.matrix.ide.plugin.domain.metadata.MtMetadataCaches;
import io.matrix.ide.plugin.domain.user.MtUserService;
import io.matrix.ide.plugin.idea.anaction.BaseMatrixAction;
import io.matrix.ide.plugin.util.FilesUtil;
import io.matrix.ide.plugin.util.PluginUtil;
import io.matrix.plugin.domain.asset.MtAsset;
import io.matrix.plugin.domain.config.ConfigManager;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PullModelAction extends BaseMatrixAction {

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        MtUserService userService = project.getService(MtUserService.class);
        if (!userService.isUserInfoReady()) {
            PluginUtil.show(MatrixBundle.message("message.notification.sync.not.login"), NotificationType.ERROR);
            return;
        }
        MtContextService contextService = project.getService(MtContextService.class);
        String title = MatrixBundle.message("message.notification.sync.task.title");
        contextService.handleMetaAsync(title, new PullModelTask(project));
    }

    static final class PullModelTask implements Runnable {
        private final Project project;

        public PullModelTask(@NotNull Project project) {
            this.project = project;
        }

        @Override
        public void run() {
            ConfigManager configManager = this.project.getService(CustomConfigService.class);
            String projectCode = configManager.getProjectCode();
            if (StrUtil.isBlank(projectCode)) {
                PluginUtil.show("Project Code未配置", NotificationType.ERROR);
                return;
            }

            MtAssetService assetService = this.project.getService(MtAssetService.class);
            try {
                List<MtAsset> assets = assetService.getAll(projectCode);
                if (assets != null && !assets.isEmpty()) {
                    for (MtAsset asset : assets) {
                        String content = asset.getText();
                        if (StrUtil.isBlank(content)) {
                            continue;
                        }
                        String fileName = asset.getName();
                        if (StrUtil.isBlank(fileName)) {
                            continue;
                        }
                        if (!fileName.endsWith(".avdl")) {
                            fileName += ".avdl";
                        }
                        // 保存到 design/cloud 目录下
                        FilesUtil.writeUtf8(content, project.getBasePath(), "design/cloud", fileName);
                    }
                    // 刷新文件系统
                    com.intellij.openapi.vfs.LocalFileSystem.getInstance()
                            .refreshAndFindFileByPath(project.getBasePath() + "/design/cloud");
                    MtMetadataCaches caches = project.getService(MtMetadataCaches.class);
                    caches.loadCloudFromDesignDir();
                }
                PluginUtil.show(MatrixBundle.message("message.notification.sync.action.suc"), MatrixBundle.message("name"));
            } catch (Exception ex) {
                PluginUtil.show(MatrixBundle.message("message.notification.sync.action.err") + ": " + ex.getMessage(), NotificationType.ERROR);
            }
        }
    }
}
