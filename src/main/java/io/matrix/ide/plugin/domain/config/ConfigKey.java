package io.matrix.ide.plugin.domain.config;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/1
 * @description 描述
 */
public enum ConfigKey {
    ;
    private final String configKey;
    private final String configDefaultValue;
    private final boolean configScalarValue;

    ConfigKey(String configKey, String configDefaultValue) {
        this(configKey, configDefaultValue, true);
    }

    ConfigKey(String configKey, String configDefaultValue, boolean configScalarValue) {
        this.configKey = configKey;
        this.configDefaultValue = configDefaultValue;
        this.configScalarValue = configScalarValue;
    }

    public String getConfigKey() {
        return configKey;
    }

    public String getConfigDefaultValue() {
        return configDefaultValue;
    }

    boolean isConfigScalarValue() {
        return configScalarValue;
    }

    public static ConfigKey fromConfigStringKey(String configStringKey) {
        for (ConfigKey keys : values()) {
            if (keys.getConfigKey().equalsIgnoreCase(configStringKey)) {
                return keys;
            }
        }
        return null;
    }
}
