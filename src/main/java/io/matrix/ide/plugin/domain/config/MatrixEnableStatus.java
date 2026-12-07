package io.matrix.ide.plugin.domain.config;

public enum MatrixEnableStatus {
    ENABLE, DISABLE, NOT_CONFIG;

    public boolean isEnable() {
        return (equals(ENABLE) || equals(NOT_CONFIG));
    }
}
