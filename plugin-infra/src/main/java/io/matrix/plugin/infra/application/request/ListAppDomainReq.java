package io.matrix.plugin.infra.application.request;

import lombok.Data;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @description 描述
 */
@Data
public class ListAppDomainReq {
    private String projectCode;
    private String appCode;
    private String version;
}
