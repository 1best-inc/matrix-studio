package io.matrix.annotation;

import static io.matrix.annotation.PersistStrategy.*;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
public enum DomainObjectType {
    ENTITY_OBJECT(SEPARATE_TABLE),
    AGGREGATE_ROOT(SEPARATE_TABLE),
    ENUM_OBJECT(EMBEDDED),
    VALUE_OBJECT(EXPAND_COLUMNS);

    private final PersistStrategy strategy;

    DomainObjectType(PersistStrategy strategy) {
        this.strategy = strategy;
    }

    public static DomainObjectType of(String code) {
        return DomainObjectType.valueOf(code.toUpperCase());
    }

    public final PersistStrategy getStrategy() {
        return strategy;
    }

    public String getAssetType() {
        return "DOMAIN_OBJECT";
    }
}
