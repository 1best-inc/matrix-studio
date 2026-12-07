package io.matrix.plugin.domain.project;

import lombok.Data;

@Data
public class MtProject {
    private String name;
    private Boolean isDemo;
    private String projectCode;
    private Integer isDeleted;
}
