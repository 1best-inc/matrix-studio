package io.matrix.plugin.domain.config;

import cn.hutool.core.util.StrUtil;
import io.matrix.plugin.domain.config.model.*;
import lombok.Data;

import java.util.List;

@Data
public abstract class ConfigManagerImpl implements ConfigManager {
    protected FormalYamlFile matrixConfig;

    public abstract String findMatrixYamlPath();

    private String needMatrixConfigPath() {
        String yamlPath = findMatrixYamlPath();
        if (!StrUtil.isBlank(yamlPath))
            return yamlPath;
        throw new RuntimeException("配置文件不存在");
    }

    public FormalYamlFile reloadConfig() {
        String path = needMatrixConfigPath();
        return loadEnterpriseConfig(path);
    }

    public abstract FormalYamlFile loadEnterpriseConfig(String path);

    public abstract List<String> possibleMatrixYamlPaths();
}
