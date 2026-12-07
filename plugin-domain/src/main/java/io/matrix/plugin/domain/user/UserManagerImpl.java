package io.matrix.plugin.domain.user;

import io.matrix.plugin.domain.config.GlobalConfigManager;

public class UserManagerImpl implements UserManager {
    public static final int REFRESH_PERMITS = 100;
    private final GlobalConfigManager globalConfigManager;
    private final UserGateway userGateway;

    public UserManagerImpl(GlobalConfigManager globalConfigManager, UserGateway userGateway) {
        this.globalConfigManager = globalConfigManager;
        this.userGateway = userGateway;
    }

    @Override
    public boolean isUserInfoReady() {
        UserInfo userInfo = getUserInfo();
        return (null != userInfo && userInfo.isValid());
    }

    public UserInfo getUserInfo() {
        return this.globalConfigManager.getUserInfo();
    }

    public UserInfo refresh() {
        UserInfo userInfo = getUserInfo();
        if (null == userInfo) {
            return null;
        }
        UserInfo newUserInfo = this.userGateway.getCurrentUserInfo();
        if (null == newUserInfo) {
            return userInfo;
        }
        this.globalConfigManager.setUserInfo(newUserInfo);
        return newUserInfo;
    }
}
