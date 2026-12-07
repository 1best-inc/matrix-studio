package io.matrix.model.context;

public enum RelationType {
    PARTNERSHIP,
    CUSTOMER_SUPPLIER,
    CONFORMIST,
    ANTICORRUPTION_LAYER,
    OPEN_HOST_SERVICE,
    PUBLISHED_LANGUAGE,
    SHARED_KERNEL,
    SEPARATE_WAYS;

    public static RelationType of(String code) {
        for (RelationType type : values()) {
            if (type.name().equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null;
    }
}
