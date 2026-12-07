package io.matrix.plugin.domain.config.notifier;

import io.matrix.plugin.domain.user.UserInfo;

public interface UserInfoChangeListener {

    void handleUserInfoChange(UserInfo userInfo);
}
