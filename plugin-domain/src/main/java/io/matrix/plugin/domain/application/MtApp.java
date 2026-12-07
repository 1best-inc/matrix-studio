package io.matrix.plugin.domain.application;

import lombok.Data;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @description 描述
 */
@Data
public class MtApp {
    private String projectCode;
    private String projectName;
    private String code;
    private String name;
    private Boolean isDemo;
    private String version;
    private String gmtCreate;
    private String creator;
    private Boolean enableModel;
}
