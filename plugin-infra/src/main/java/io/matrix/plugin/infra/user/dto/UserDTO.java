package io.matrix.plugin.infra.user.dto;

import lombok.Data;

@Data
public class UserDTO {
    private String prefixName;
    private String tenantId;
    private String userId;
    private String userName;
}
