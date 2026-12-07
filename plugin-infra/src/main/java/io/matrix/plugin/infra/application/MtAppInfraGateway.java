package io.matrix.plugin.infra.application;

import io.matrix.plugin.domain.application.MtAppGateway;
import io.matrix.plugin.infra.http.ClientManager;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @description 描述
 */
public abstract class MtAppInfraGateway implements MtAppGateway {
    private final ClientManager clientManager;

    public MtAppInfraGateway(ClientManager clientManager) {
        this.clientManager = clientManager;
    }
}
