package io.matrix.plugin.domain.config;

import io.matrix.plugin.domain.user.UserInfo;

public interface GlobalConfigManager {

    UserInfo getUserInfo();

    void setUserInfo(UserInfo userInfo);

    void invalidUserInfo();

    String getUserAgent();

    String getMatrixClientUUID();

    void setMatrixClientUUID(String uuid);
}
