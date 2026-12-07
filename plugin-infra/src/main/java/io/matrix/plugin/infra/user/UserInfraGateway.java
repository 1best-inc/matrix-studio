package io.matrix.plugin.infra.user;

import io.matrix.plugin.domain.user.UserGateway;
import io.matrix.plugin.domain.user.UserInfo;
import io.matrix.plugin.infra.http.ClientManager;

public abstract class UserInfraGateway implements UserGateway {
    private final ClientManager clientManager;

    public UserInfraGateway(ClientManager clientManager) {
        this.clientManager = clientManager;
    }

    public UserInfo getCurrentUserInfo() {
        return null;
    }
}
