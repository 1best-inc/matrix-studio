package io.matrix.plugin.domain.user;

import lombok.Data;

@Data
public final class UserInfo {
    private String prefixName;
    private String tenantId;
    private String userId;
    private String userName;

    public boolean isValid() {
        return true;
    }

    public static UserInfo trialUser() {
        UserInfo userInfo = new UserInfo();
        userInfo.setTenantId("t_001");
        userInfo.setUserId("demo");
        userInfo.setUserName("实验用户");
        return userInfo;
    }
}
