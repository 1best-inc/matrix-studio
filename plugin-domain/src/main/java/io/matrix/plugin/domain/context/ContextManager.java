package io.matrix.plugin.domain.context;

public interface ContextManager {

    boolean isEnterprise();

    boolean isCenterApp();

    boolean isHasPermission(PermissionKey permissionKey);

    boolean enableModel();
}
