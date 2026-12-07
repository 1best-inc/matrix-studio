package io.matrix.ide.plugin.domain.common;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.domain.config.BaseConfigRepo;
import io.matrix.ide.plugin.domain.config.CustomConfigService;
import io.matrix.ide.plugin.domain.config.MatrixEnableStatus;
import io.matrix.ide.plugin.domain.user.MtUserService;
import io.matrix.ide.plugin.util.ThreadUtil;
import io.matrix.plugin.domain.context.ContextManagerImpl;
import io.matrix.plugin.domain.context.PermissionKey;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.locks.ReentrantLock;

@Service({Service.Level.PROJECT})
public final class MtContextService extends ContextManagerImpl {
    private final ReentrantLock metadataHandleLock;
    private final Project project;
    private boolean projectReady;
    private volatile boolean metadataHandling;
    private BaseConfigRepo baseConfigRepo;

    public MtContextService(Project project) {
        super(project.getService(MtUserService.class),
                project.getService(CustomConfigService.class));
        this.metadataHandleLock = new ReentrantLock();
        this.project = project;
        this.baseConfigRepo = project.getService(BaseConfigRepo.class);
    }

    public Project getProject() {
        return this.project;
    }

    @Override
    public boolean isConfigReady() {
        return false;
    }

    @Override
    public boolean isMatrixNotConfig() {
        return false;
    }

    @Override
    public boolean isMatrixEnable() {
        return baseConfigRepo.getState().getEnableStatus().isEnable();
    }

    @Override
    public boolean isMatrixDisable() {
        return !isMatrixEnable();
    }

    @Override
    public boolean isSupportBatchCudAsync() {
        return false;
    }

    @Override
    public boolean isEnterprise() {
        return false;
    }

    @Override
    public boolean isCenterApp() {
        return false;
    }

    @Override
    public boolean isHasPermission(PermissionKey permissionKey) {
        return true;
    }

    @Override
    public boolean enableModel() {
        return false;
    }

    public void handleMetaAsync( String taskTitle,  Runnable action) {
        ThreadUtil.runOnEDT(action);
    }

    public void setMatrixStatus(@NotNull MatrixEnableStatus status) {
        baseConfigRepo.getState().setEnableStatus(status);
    }

    public void enableMatrix() {
        setMatrixStatus(MatrixEnableStatus.ENABLE);
    }

    public void notConfigMatrix() {
        setMatrixStatus(MatrixEnableStatus.NOT_CONFIG);
    }

    public void disableMatrix() {
        setMatrixStatus(MatrixEnableStatus.DISABLE);
    }
}
