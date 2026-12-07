package io.matrix.ide.plugin.idea.messaging;

import com.intellij.util.messages.Topic;
import io.matrix.ide.plugin.idea.messaging.handler.MatrixYamlFileHandler;
import io.matrix.plugin.domain.config.notifier.ApiConfigChangeListener;
import io.matrix.plugin.domain.config.notifier.MetadataChangeListener;
import io.matrix.plugin.domain.config.notifier.NormalConfigChangeListener;
import io.matrix.plugin.domain.config.notifier.UserInfoChangeListener;

public final class Topics {

    public static final Topic<MatrixYamlFileHandler> MATRIX_YAML_CHANGE = Topic.create("Matrix配置变更", MatrixYamlFileHandler.class);

    public static final Topic<NormalConfigChangeListener> NORMAL_CONFIG_CHANGE = Topic.create("普通配置变更", NormalConfigChangeListener.class);

    public static final Topic<MetadataChangeListener> METADATA_CHANGE = Topic.create("元数据变更", MetadataChangeListener.class);

    public static final Topic<UserInfoChangeListener> USER_INFO_CHANGE = Topic.create("用户信息变更", UserInfoChangeListener.class);

    public static final Topic<ApiConfigChangeListener> API_CONFIG_CHANGE = Topic.create("API配置变更", ApiConfigChangeListener.class);
}
