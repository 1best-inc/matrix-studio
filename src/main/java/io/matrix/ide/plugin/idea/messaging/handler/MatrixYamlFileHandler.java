package io.matrix.ide.plugin.idea.messaging.handler;

import cn.hutool.core.util.StrUtil;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectLocator;
import com.intellij.openapi.vfs.AsyncFileListener;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import io.matrix.ide.plugin.domain.config.CustomConfigService;
import io.matrix.ide.plugin.util.ThreadUtil;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class MatrixYamlFileHandler implements AsyncFileListener {

    private static final String[] RAG_SUPPORTED_EXTENSIONS = {
            // 文档
            ".md", ".markdown", ".txt",
            // Java / Kotlin
            ".java", ".kt", ".kts",
            // 前端
            ".js", ".jsx", ".ts", ".tsx", ".vue", ".css", ".scss", ".html",
            // 脚本
            ".py", ".rb", ".go", ".rs", ".sh", ".bash", ".ps1",
            // 配置
            ".yaml", ".yml", ".json", ".toml", ".xml", ".properties",
            // 数据库
            ".sql",
            // 其他
            ".gradle", ".gradle.kts", ".env", ".gitignore", ".dockerfile"
    };

    @Override
    public @Nullable ChangeApplier prepareChange(@NotNull List<? extends @NotNull VFileEvent> events) {
        Intrinsics.checkNotNullParameter(events, "events");
        if (events.isEmpty())
            return null;

        List<VFileEvent> configEvents = new ArrayList<>();
        List<VFileEvent> ragEvents = new ArrayList<>();

        for (VFileEvent event : events) {
            if (isMatrixConfigFile(event)) {
                configEvents.add(event);
            } else if (isRagSupportedFile(event)) {
                ragEvents.add(event);
            }
        }

        if (configEvents.isEmpty() && ragEvents.isEmpty())
            return null;

        return new ChangeApplier() {
            @Override
            public void afterVfsChange() {
                ThreadUtil.runOnEDT(() -> {
                    Project project = null;
                    for (VFileEvent event : configEvents) {
                        VirtualFile file = event.getFile();
                        if (file == null) continue;
                        if (project == null) {
                            project = ProjectLocator.getInstance().guessProjectForFile(file);
                        }
                        onMatrixYamlChange(project, file);
                    }

                    for (VFileEvent event : ragEvents) {
                        VirtualFile file = event.getFile();
                        if (file == null) continue;
                        onRagFileChange(event);
                    }
                });
            }
        };
    }

    private void onRagFileChange(@NotNull VFileEvent event) {
        String path = event.getPath();

//        if (event instanceof VFileCreateEvent) {
//            RagManager.Companion.loadDocument(path);
//        } else if (event instanceof VFileDeleteEvent) {
//            RagManager.Companion.removeDocument(path);
//        } else if (event instanceof VFilePropertyChangeEvent) {
//            RagManager.Companion.reloadDocument(path);
//        }
    }

    private void onMatrixYamlChange(final Project project, VirtualFile file) {
        if (project == null) return;
        CustomConfigService configService = project.getService(CustomConfigService.class);
        configService.reloadConfig();
    }

    private boolean isMatrixConfigFile(@NotNull VFileEvent event) {
        String path = event.getPath();
        return StrUtil.contains(path, "matrix.yml") || StrUtil.contains(path, "matrix.yaml");
    }

    private boolean isRagSupportedFile(@NotNull VFileEvent event) {
        String path = event.getPath();
        for (String ext : RAG_SUPPORTED_EXTENSIONS) {
            if (path.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }
}
