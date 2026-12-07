package io.matrix.plugin.domain.config.notifier;

public interface NormalConfigChangeListener {

    void handleConfigChange(Object oldValue, Object newValue);

    void handleConfigChange(ConfigType configType, Object oldValue, Object newValue);

    enum ConfigType {
        PROJECT_CONFIG, APP_CONFIG, YAML_CONFIG
    }
}
