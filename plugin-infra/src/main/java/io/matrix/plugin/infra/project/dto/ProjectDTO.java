package io.matrix.plugin.infra.project.dto;

import lombok.Data;

@Data
public class ProjectDTO {
    private String projectCode;
    private String name;
    private String description;
    private Boolean isDemo;
    private Integer isDeleted;
}
