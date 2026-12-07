package io.matrix.ide.plugin.domain.user;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.domain.config.GlobalConfigService;
import io.matrix.plugin.domain.user.UserManagerImpl;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/9
 * @description 描述
 */
@Service(Service.Level.PROJECT)
public final class MtUserService extends UserManagerImpl {

    public MtUserService(Project project) {
        super(project.getService(GlobalConfigService.class), project.getService(UserGatewayService.class));
    }
}
