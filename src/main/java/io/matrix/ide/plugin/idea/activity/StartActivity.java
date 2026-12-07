package io.matrix.ide.plugin.idea.activity;

import cn.hutool.core.util.StrUtil;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import com.intellij.ui.EditorNotifications;
import io.matrix.ide.plugin.MatrixBundle;
import io.matrix.ide.plugin.domain.common.MtContextService;
import io.matrix.ide.plugin.domain.config.AssociationConfigRepo;
import io.matrix.ide.plugin.domain.config.CustomConfigService;
import io.matrix.ide.plugin.domain.metadata.MtMetadataService;
import io.matrix.ide.plugin.domain.user.MtUserService;
import io.matrix.ide.plugin.idea.MatrixProject;
import io.matrix.ide.plugin.idea.toolwindow.appconfig.YamlConfigService;
import io.matrix.ide.plugin.util.ConfigUtil;
import io.matrix.ide.plugin.util.ThreadUtil;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class StartActivity implements ProjectActivity {

    @Override
    public @Nullable Object execute(@NotNull Project project, @NotNull Continuation<? super Unit> continuation) {
        System.out.println("StartActivity.runActivity");
        initOnceAfterAppStart();
        initForProject(project);
        try {
            start(project);
        } catch (Exception e) {
            e.printStackTrace();
        }
        MatrixProject matrixProject = project.getService(MatrixProject.class);
        if (matrixProject == null) {
            throw new IllegalStateException("MatrixProject is null");
        }
        matrixProject.updateUi();
        return null;
    }

    private void start(Project project) {
        ThreadUtil.runOnEDT(() -> {
            MtContextService contextService = project.getService(MtContextService.class);
            if (contextService.isMatrixEnable()) {
                StartActivity.this.loadMatrixYamlConfig(project);
                StartActivity.this.loadBwDiConfig(project);
            }
            StartActivity.this.afterMatrixCheck(project);
        });
    }

    private void afterMatrixCheck(Project project) {
        MtContextService contextService = project.getService(MtContextService.class);
        if (contextService.isMatrixEnable()) {
            MtUserService userService = project.getService(MtUserService.class);
            if (userService.isUserInfoReady()) {
                this.updateMetadataCache(project);
            }
        }
    }

    private void updateMetadataCache(Project project) {
        MtMetadataService metadataService = project.getService(MtMetadataService.class);
        String title = MatrixBundle.message("message.notification.sync.task.title");
//        AppUiUtil.runBackgroundTask(project, title, metadataService::checkAndUpdateMetadataCache);
    }

    private void loadBwDiConfig(Project project) {

    }

    private void loadMatrixYamlConfig(Project project) {
        CustomConfigService configService = project.getService(CustomConfigService.class);
        String matrixYamlPath = configService.findMatrixYamlPath();
        if (StrUtil.isEmpty(matrixYamlPath)) {
            ThreadUtil.runOnEDT(() -> ConfigUtil.showMessageToCreateYaml(project));
            return;
        }

        AssociationConfigRepo configRepo = project.getService(AssociationConfigRepo.class);
        if (StrUtil.isNotEmpty(matrixYamlPath)) {
            YamlConfigService yamlConfigService = project.getService(YamlConfigService.class);
            try {
                MtUserService userService = project.getService(MtUserService.class);
                if (userService.isUserInfoReady()) {
                    configService.reloadConfig();
                } else {
                    yamlConfigService.validateYamlFormat(configRepo.getEnterpriseConfig());
                }
            } catch (Exception e) {
                String message = e.getMessage();
                Intrinsics.checkNotNull(message);
                ConfigUtil.showMessageToUpdateYaml(project, message);
                return;
            }
        }
        ThreadUtil.runOnEDT(() -> EditorNotifications.getInstance(project).updateAllNotifications());
    }

    private void initOnceAfterAppStart() {

    }

    private void initForProject(Project project) {

    }
}
