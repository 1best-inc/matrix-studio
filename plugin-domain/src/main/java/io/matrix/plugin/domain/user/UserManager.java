package io.matrix.plugin.domain.user;

public interface UserManager {

    boolean isUserInfoReady();

    UserInfo getUserInfo();
}
