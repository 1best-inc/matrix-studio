package io.matrix.plugin.infra.application.dto;

import lombok.Data;

@Data
public class AppDomainDTO {
    private String projectCode;
    private String name;
    private String displayName;
}
