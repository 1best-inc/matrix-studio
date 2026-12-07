package io.matrix.ide.plugin.domain.application;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.domain.common.GatewayClientService;
import io.matrix.plugin.infra.application.MtAppInfraGateway;

@Service({Service.Level.PROJECT})
public final class AppGatewayService extends MtAppInfraGateway {

    public AppGatewayService(Project project) {
        super(project.getService(GatewayClientService.class));
    }
}
