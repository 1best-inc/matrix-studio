package io.matrix.plugin.domain.project;

import lombok.Data;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @description 描述
 */
@Data
public class ProjectInfo {
    private Boolean isDemo;
    private String name;
    private String projectCode;
    private Integer isDeleted;
}
