package io.matrix.ide.plugin.domain.application;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.domain.config.AssociationConfigRepo;
import io.matrix.plugin.domain.application.MtApp;
import io.matrix.plugin.domain.application.MtAppGateway;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/9
 * @description 描述
 */
@Service(Service.Level.PROJECT)
public final class MtAppService {
    private final Project project;
    private final AssociationConfigRepo configRepo;
    private final MtAppGateway appGateway;

    public MtAppService(Project project) {
        this.project = project;
        this.configRepo = project.getService(AssociationConfigRepo.class);
        this.appGateway = project.getService(AppGatewayService.class);
    }

    public MtApp getApp() {
        // TODO: Implement this method
        MtApp app = new MtApp();
        app.setProjectCode("projectCode");
        app.setCode("appCode");
        app.setVersion("1.0.0");
        return app;
    }
}
