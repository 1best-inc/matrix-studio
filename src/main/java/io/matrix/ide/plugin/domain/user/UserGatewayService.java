package io.matrix.ide.plugin.domain.user;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.domain.common.GatewayClientService;
import io.matrix.plugin.infra.user.UserInfraGateway;

@Service({Service.Level.PROJECT})
public final class UserGatewayService extends UserInfraGateway {
    private final Project project;

    public UserGatewayService(Project project) {
        super(project.getService(GatewayClientService.class));
        this.project = project;
    }
}
