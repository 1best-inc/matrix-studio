package io.matrix.ide.plugin.idea.anaction.codescan;

import com.intellij.ide.projectView.impl.nodes.PsiDirectoryNode;
import com.intellij.notification.Notification;
import com.intellij.notification.NotificationAction;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.DataKey;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import com.intellij.psi.*;
import io.matrix.ide.plugin.MatrixBundle;
import io.matrix.ide.plugin.domain.codescan.CodeScanService;
import io.matrix.ide.plugin.domain.codescan.model.ScanResult;
import io.matrix.ide.plugin.domain.common.MtContextService;
import io.matrix.ide.plugin.domain.user.MtUserService;
import io.matrix.ide.plugin.idea.anaction.BaseMatrixAction;
import io.matrix.ide.plugin.util.PluginUtil;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;

public class ExpToModelAction extends BaseMatrixAction {

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        MtUserService userService = project.getService(MtUserService.class);
        if (!userService.isUserInfoReady()) {
            PluginUtil.show(MatrixBundle.message("message.notification.sync.not.login"), NotificationType.ERROR);
            return;
        }
        PsiClass[] psiClasses = getPsiClasses(evt, project);
        if (psiClasses == null) {
            PluginUtil.show(MatrixBundle.message("scan.error.no.class"), NotificationType.ERROR);
            return;
        }
        MtContextService contextService = project.getService(MtContextService.class);
        contextService.handleMetaAsync(MatrixBundle.message("scan.task.title"), new ScanCodeTask(project, psiClasses));
    }

    private PsiClass[] getPsiClasses(AnActionEvent evt, Project project) {
        PsiFile psiFile = null;
        Editor editor = evt.getData(CommonDataKeys.EDITOR);
        if (editor == null) {
            psiFile = evt.getData(CommonDataKeys.PSI_FILE);
        } else {
            psiFile = PsiDocumentManager.getInstance(project).getPsiFile(editor.getDocument());
        }
        if (psiFile instanceof PsiJavaFile javaFile) {
            return javaFile.getClasses();
        }
        Object[] selectedItems = evt.getData(DataKey.create("selectedItems"));
        if (null == selectedItems || selectedItems.length == 0) {
            return null;
        }
        if (selectedItems[0] instanceof PsiDirectoryNode node) {
            PsiDirectory psiDirectory = node.getValue();
            return Arrays.stream(psiDirectory.getFiles())
                    .flatMap(file -> file instanceof PsiJavaFile javaFile ? Arrays.stream(javaFile.getClasses()) : null)
                    .map(PsiClass.class::cast)
                    .toArray(PsiClass[]::new);
        }
        return null;
    }

    static final class ScanCodeTask implements Runnable {
        private final Project project;
        private final PsiClass[] psiClasses;

        public ScanCodeTask(@NotNull Project project, PsiClass[] psiClasses) {
            this.project = project;
            this.psiClasses = psiClasses;
        }

        @Override
        public void run() {
            CodeScanService scanService = this.project.getService(CodeScanService.class);
            ScanResult scanResult = scanService.scanClasses(List.of(psiClasses));
            if (scanResult.getResultMap().isEmpty()) {
                PluginUtil.show(MatrixBundle.message("info.scan.result.empty"), MatrixBundle.message("name"));
                return;
            }
            if (!scanResult.getErrors().isEmpty()) {
                Notification notification = PluginUtil.create(MatrixBundle.message("info.scan.result.error"), NotificationType.ERROR);
                DumbAwareAction createAction = NotificationAction.create(MatrixBundle.message("scan.error.view"), evt -> {
                    // TODO: 跳转查看扫描错误查看对话框
                });
                notification.addAction(createAction);
                notification.notify(project);
                return;
            }
            PluginUtil.show(MatrixBundle.message("scan.complete.message"), MatrixBundle.message("name"));
        }
    }
}
