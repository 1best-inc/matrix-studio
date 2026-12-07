package io.matrix.plugin.domain.config.model;

import lombok.Data;

@Data
public class ProjectConfig {
    private String code;
    private String archPattern = "DDD_ONION";
    private String root;
    private String design = "design";
}
