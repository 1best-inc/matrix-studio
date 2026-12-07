package io.matrix.ide.plugin.domain.common;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.domain.config.AssociationConfigRepo;
import io.matrix.ide.plugin.domain.config.GlobalConfigService;
import io.matrix.plugin.infra.http.ClientManagerImpl;

@Service(Service.Level.PROJECT)
public final class GatewayClientService extends ClientManagerImpl {
    private final AssociationConfigRepo configRepo;

    public GatewayClientService(Project project) {
        super(project.getService(GlobalConfigService.class));
        configRepo = project.getService(AssociationConfigRepo.class);
    }
}
