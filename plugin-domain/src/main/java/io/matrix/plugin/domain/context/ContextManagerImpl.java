package io.matrix.plugin.domain.context;

import io.matrix.plugin.domain.config.ConfigManager;
import io.matrix.plugin.domain.user.UserManager;

public abstract class ContextManagerImpl implements ContextManager {
    protected final UserManager userManager;
    protected final ConfigManager configManager;

    public ContextManagerImpl(UserManager userManager, ConfigManager configManager) {
        this.userManager = userManager;
        this.configManager = configManager;
    }

    public boolean isProjectReady() {
        return true;
    }

    public boolean isMsgWorks() {
        return true;
    }

    public boolean isUserInfoReady() {
        return this.userManager.isUserInfoReady();
    }

    public abstract boolean isConfigReady();

    public abstract boolean isMatrixNotConfig();

    public abstract boolean isMatrixEnable();

    public abstract boolean isMatrixDisable();

    public abstract boolean isSupportBatchCudAsync();
}
