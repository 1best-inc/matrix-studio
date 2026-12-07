package io.matrix.plugin.domain.config;

import io.matrix.plugin.domain.user.UserInfo;
import lombok.Data;

@Data
public abstract class GlobalConfigManagerImpl implements GlobalConfigManager {
    private UserInfo userInfo = UserInfo.trialUser();
    private String userAgent;
    private String matrixClientUUID;

    public void invalidUserInfo() {
        this.userInfo = null;
    }
}
