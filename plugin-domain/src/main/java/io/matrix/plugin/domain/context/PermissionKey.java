package io.matrix.plugin.domain.context;

public enum PermissionKey {
    MERGE_MODEL("codescansWrite", "模型合并", false),
    DEPLOYMENT("appDeploymentInCenterApp", "应用部署", false),
    REPORT_API("interfaceManage", "上报API", false),
    LIST_BUSINESS("businessCapabilityInCenterApp", "应用下商业能力查看", true);

    private final String code;
    private final String displayName;
    private final boolean isDefault;

    PermissionKey(String code, String displayName, boolean isDefault) {
        this.code = code;
        this.displayName = displayName;
        this.isDefault = isDefault;
    }

    public final String getCode() {
        return this.code;
    }

    public final String getDisplayName() {
        return this.displayName;
    }

    public final boolean isDefault() {
        return this.isDefault;
    }
}
