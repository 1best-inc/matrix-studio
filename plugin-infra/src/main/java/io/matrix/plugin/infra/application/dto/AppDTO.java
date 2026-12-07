package io.matrix.plugin.infra.application.dto;

import lombok.Data;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @description 描述
 */
@Data
public class AppDTO {
    private String projectCode;
    private String projectName;
    private String applicationCode;
    private String name;
    private Boolean isDemo;
    private String type;
    private String resourceType;
    private String source;
}
