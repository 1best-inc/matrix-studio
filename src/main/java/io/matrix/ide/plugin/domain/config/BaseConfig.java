package io.matrix.ide.plugin.domain.config;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BaseConfig {
    private MatrixEnableStatus enableStatus = MatrixEnableStatus.NOT_CONFIG;

    public BaseConfig(MatrixEnableStatus enableStatus) {
        this.enableStatus = enableStatus;
    }

    public BaseConfig copy(){
        return new BaseConfig(enableStatus);
    }
}
