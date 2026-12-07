package io.matrix.plugin.domain.config.model;

import lombok.Data;

@Data
public class ApplicationConfig {
    // 同服务端的contextId
    private String code;
    private String version;
}
