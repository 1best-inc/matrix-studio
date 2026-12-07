package io.matrix.ide.plugin.idea.messaging;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import io.matrix.model.module.MdModule;
import io.matrix.plugin.domain.config.notifier.MetadataChangeListener;
import io.matrix.plugin.domain.config.notifier.NormalConfigChangeListener;
import io.matrix.plugin.domain.config.notifier.UserInfoChangeListener;
import io.matrix.plugin.domain.user.UserInfo;

import java.util.List;

@Service({Service.Level.PROJECT})
public final class ProjectMsgPublisher {
    private final Project project;

    public ProjectMsgPublisher(Project project) {
        this.project = project;
    }

    public void notifyNormalConfigChange(Object oldValue, Object newValue) {
        NormalConfigChangeListener handler = this.project.getMessageBus().syncPublisher(Topics.NORMAL_CONFIG_CHANGE);
        handler.handleConfigChange(oldValue, newValue);
    }

    public void notifyNormalConfigChange(NormalConfigChangeListener.ConfigType configType, Object oldValue, Object newValue) {
        NormalConfigChangeListener handler = this.project.getMessageBus().syncPublisher(Topics.NORMAL_CONFIG_CHANGE);
        handler.handleConfigChange(configType, oldValue, newValue);
    }

    public void notifyUserInfoChange(UserInfo userInfo) {
        UserInfoChangeListener handler = this.project.getMessageBus().syncPublisher(Topics.USER_INFO_CHANGE);
        handler.handleUserInfoChange(userInfo);
    }

    public void notifyMetadataChange(List<MdModule> modules) {
        MetadataChangeListener handler = this.project.getMessageBus().syncPublisher(Topics.METADATA_CHANGE);
        handler.handleMetadataChange(modules);
    }
}
