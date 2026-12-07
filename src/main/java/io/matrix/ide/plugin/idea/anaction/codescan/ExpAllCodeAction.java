package io.matrix.ide.plugin.idea.anaction.codescan;

import com.intellij.notification.Notification;
import com.intellij.notification.NotificationAction;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.MatrixBundle;
import io.matrix.ide.plugin.domain.codescan.CodeScanService;
import io.matrix.ide.plugin.domain.codescan.model.ScanContext;
import io.matrix.ide.plugin.domain.codescan.model.ScanResult;
import io.matrix.ide.plugin.domain.common.MtContextService;
import io.matrix.ide.plugin.domain.project.MtProjectService;
import io.matrix.ide.plugin.domain.user.MtUserService;
import io.matrix.ide.plugin.idea.anaction.BaseMatrixAction;
import io.matrix.ide.plugin.util.FilesUtil;
import io.matrix.ide.plugin.util.PluginUtil;
import io.matrix.idl.writer.MdModelWriter;
import io.matrix.model.MdBlueprint;
import io.matrix.model.StringExt;
import io.matrix.model.context.MdBoundedContext;
import io.matrix.model.file.MdFile;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExpAllCodeAction extends BaseMatrixAction {

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        MtUserService userService = project.getService(MtUserService.class);
        if (!userService.isUserInfoReady()) {
            PluginUtil.show(MatrixBundle.message("message.notification.sync.not.login"), NotificationType.ERROR);
            return;
        }
        MtContextService contextService = project.getService(MtContextService.class);
        contextService.handleMetaAsync("扫描模型", new ScanAllTask(project));
    }

    static final class ScanAllTask implements Runnable {
        private final Project project;

        public ScanAllTask(@NotNull Project project) {
            this.project = project;
        }

        @Override
        public void run() {
            CodeScanService scanService = this.project.getService(CodeScanService.class);
            ScanResult scanResult = scanService.scanAllMeta();
            if (scanResult.getResultMap().isEmpty()) {
                PluginUtil.show(MatrixBundle.message("info.scan.result.empty"), MatrixBundle.message("name"));
                return;
            }
            if (!scanResult.getErrors().isEmpty()) {
                Notification notification = PluginUtil.create(MatrixBundle.message("info.scan.result.error"), NotificationType.ERROR);
                DumbAwareAction createAction = NotificationAction.create("查看错误", evt -> {
                    // TODO: 跳转查看扫描错误查看对话框
                });
                notification.addAction(createAction);
                notification.notify(project);
                return;
            }
            storeModelToLocal(project);
            PluginUtil.show("模型扫描完成并已保存至design/local", MatrixBundle.message("name"));
        }

        private void storeModelToLocal(Project project) {
            try {
                Collection<MdFile> mdFiles = ScanContext.globalScanContext().toMdFiles();
                if (mdFiles == null || mdFiles.isEmpty()) return;
                MtProjectService projectService = project.getService(MtProjectService.class);
                // Group by domain code
                Map<String, List<MdFile>> batchFiles = mdFiles.stream()
                        .filter(file -> file.getAssetType() != null && file.getDomainCode() != null)
                        .collect(Collectors.groupingBy(file -> file.getDomainCode()));

                batchFiles.forEach((key, value) -> {
                    try {
                        MdBlueprint blueprint = new MdBlueprint();
                        MdBoundedContext tempContext = MdBoundedContext.of(StringExt.toPascalCase(key + "Context"), value);
                        blueprint.addBoundedContext(tempContext);
                        projectService.injectArchetype(blueprint);
                        String mdl = MdModelWriter.toIdl(blueprint);
                        FilesUtil.writeUtf8(mdl, project.getBasePath(), "design/local", key + ".avdl");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
                // 刷新文件系统
                com.intellij.openapi.vfs.LocalFileSystem.getInstance()
                        .refreshAndFindFileByPath(project.getBasePath() + "/design/local");
            } catch (Exception e) {
                PluginUtil.show("保存模型失败: " + e.getMessage(), NotificationType.ERROR);
            }
        }
    }
}
