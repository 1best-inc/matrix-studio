package io.matrix.ide.plugin.util;

import cn.hutool.core.io.IoUtil;
import com.intellij.notification.Notification;
import com.intellij.notification.NotificationAction;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.fileEditor.OpenFileDescriptor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import io.matrix.ide.plugin.MatrixBundle;
import io.matrix.ide.plugin.domain.common.MtContextService;
import io.matrix.plugin.domain.config.ConfigFileUtil;
import io.matrix.plugin.domain.config.model.FormalYamlFile;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public final class ConfigUtil {

    public static final ConfigUtil INSTANCE = new ConfigUtil();

    public static void showMessageToMergeYaml(@NotNull Project project) {
        Intrinsics.checkNotNullParameter(project, "project");
        int showOkCancelDialog = Messages.showOkCancelDialog(MatrixBundle.message("yaml.dialog.message.create.merge"),
                MatrixBundle.message("name"), "新建与迁移", "取消", null);
        if (showOkCancelDialog == 0) {
            INSTANCE.mergeModulesYamlToMatrixYaml(project);
        }
    }

    private CompletableFuture<Void> mergeModulesYamlToMatrixYaml(Project project) {
        return ThreadUtil.executeOnPooledThread(false, false, new MergeModulesYamlTask(project));
    }

    public static void showMessageToUpdateYaml(Project project, String message) {

    }

    public static void showMessageToCreateYaml(@NotNull Project project) {
        Intrinsics.checkNotNullParameter(project, "project");
        Notification notification = PluginUtil.INSTANCE.getNORMAL_GROUP().createNotification(
                MatrixBundle.message("name"), MatrixBundle.message("yaml.dialog.message.create"),
                NotificationType.INFORMATION);
        NotificationAction agreeMerge = NotificationAction.createSimple("新建", createYaml(project));
        NotificationAction closeButton = NotificationAction.createSimple("关闭当前项目Matrix支持", closeProject(project));
        notification.addAction(agreeMerge);
        notification.addAction(closeButton);
        notification.notify(project);
    }

    private static Runnable createYaml(Project project) {
        return () -> {
            String basePath = project.getBasePath();
            String pkg = basePath + "/.matrix";
            File file = new File(pkg);
            if (!file.exists() && !file.isDirectory())
                file.mkdirs();
            pkg = basePath + "/.matrix/matrix.yml";
            try {
                BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(pkg, Charset.forName("UTF-8")));
                Throwable throwable = null;
                try {
                    BufferedWriter writer = bufferedWriter;
                    writer.write(INSTANCE.getMatrixConfigFormProject(project));
                } catch (Throwable exception) {
                    throwable = exception;
                    throw exception;
                } finally {
                    IoUtil.close(bufferedWriter);
                }
                INSTANCE.openYamlFile(project, pkg);
            } catch (IOException e) {
                e.printStackTrace();
            }
        };
    }

    public String getMatrixConfigTextFromTemplate(@NotNull Project project) {
        Intrinsics.checkNotNullParameter(project, "project");
        String readText = FilesUtil.readUtf8Str("templates/enterprise.yaml");
        return getEnterPriseMatrixReadyYaml(project, readText);
    }

    public FormalYamlFile getMatrixConfigFromTemplate(@NotNull Project project) {
        String text = getMatrixConfigTextFromTemplate(project);
        return ConfigFileUtil.parseYaml(text, FormalYamlFile.class);
    }

    public String getMatrixConfigFormProject(@NotNull Project project) {
        FormalYamlFile config = getMatrixConfigFromTemplate(project);
        return ConfigFileUtil.toYaml(config);
    }

    private String getEnterPriseMatrixReadyYaml(Project project, String yamlString) {
        return yamlString;
    }

    public void openYamlFile(@NotNull Project project, @NotNull String yamlFilePath) {
        Intrinsics.checkNotNullParameter(project, "project");
        Intrinsics.checkNotNullParameter(yamlFilePath, "yamlFilePath");
        ThreadUtil.runOnEDT(new OpenYamlTask(yamlFilePath, project));
    }

    static class OpenYamlTask implements Runnable {
        private final String yamlFilePath;
        private final Project project;

        public OpenYamlTask(String yamlFilePath, Project project) {
            this.yamlFilePath = yamlFilePath;
            this.project = project;
        }

        @Override
        public void run() {
            VirtualFile yamlVirtualFile = LocalFileSystem.getInstance().refreshAndFindFileByIoFile(new File(this.yamlFilePath));
            if (yamlVirtualFile != null) {
                (new OpenFileDescriptor(this.project, yamlVirtualFile)).navigate(true);
            }
        }
    }

    private static Runnable closeProject(Project project) {
        return () -> {
            MtContextService contextService = project.getService(MtContextService.class);
            contextService.disableMatrix();
            PluginUtil.show("已关闭当前项目Matrix支持，可在Matrix配置中重新开启", MatrixBundle.message("name"));
        };
    }

    static class MergeModulesYamlTask implements Supplier<Void> {
        private final Project project;

        public MergeModulesYamlTask(Project project) {
            this.project = project;
        }

        @Override
        public Void get() {
            // TODO: Implement this method
            return null;
        }
    }
}
