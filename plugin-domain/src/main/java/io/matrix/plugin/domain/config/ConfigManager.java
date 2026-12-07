package io.matrix.plugin.domain.config;

import io.matrix.plugin.domain.config.model.FormalYamlFile;
import io.matrix.plugin.domain.ArchPattern;

public interface ConfigManager {

    FormalYamlFile getMatrixConfig();

    void setMatrixConfig(FormalYamlFile config);

    FormalYamlFile reloadConfig();

    default ArchPattern getArchPattern() {
        if (getMatrixConfig() == null) {
            return ArchPattern.DDD_MATRIX;
        }
        String pattern = getMatrixConfig().getMatrix().getProject().getArchPattern();
        return ArchPattern.of(pattern);
    }

    default String getProjectRoot() {
        if (getMatrixConfig() == null) {
            return null;
        }
        return getMatrixConfig().getMatrix().getProject().getRoot();
    }

    default String getAppCode() {
        if (getMatrixConfig() == null) {
            return null;
        }
        return getMatrixConfig().getMatrix().getApplication().getCode();
    }

    default String getProjectCode() {
        if (getMatrixConfig() == null) {
            return null;
        }
        return getMatrixConfig().getMatrix().getProject().getCode();
    }
}
