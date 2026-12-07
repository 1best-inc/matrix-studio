package io.matrix.ide.plugin.idea.anaction.config;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.idea.anaction.BaseMatrixAction;
import io.matrix.ide.plugin.idea.toolwindow.appconfig.YamlConfigService;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public class ScanConfigYamlAction extends BaseMatrixAction {

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        Intrinsics.checkNotNullParameter(evt, "e");
        Intrinsics.checkNotNull(project);

        YamlConfigService configService = project.getService(YamlConfigService.class);
        if (configService == null) {
            throw new RuntimeException("YamlConfigService is null");
        }
        configService.change();
    }
}
