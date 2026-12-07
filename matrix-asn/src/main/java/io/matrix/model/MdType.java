package io.matrix.model;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
public enum MdType {
    BOOLEAN("Boolean", "java.lang.Boolean", MdTypeGroup.PRIMITIVE),
    BYTE("Byte", "java.lang.Byte", MdTypeGroup.PRIMITIVE),
    CHAR("Char", "java.lang.Character", MdTypeGroup.PRIMITIVE),
    SHORT("Short", "java.lang.Short", MdTypeGroup.PRIMITIVE),
    INTEGER("Integer", "java.lang.Integer", MdTypeGroup.PRIMITIVE),
    LONG("Long", "java.lang.Long", MdTypeGroup.PRIMITIVE),
    FLOAT("Float", "java.lang.Float", MdTypeGroup.PRIMITIVE),
    DOUBLE("Double", "java.lang.Double", MdTypeGroup.PRIMITIVE),
    OBJECT("Object", "java.lang.Object", MdTypeGroup.PRIMITIVE),
    STRING("String", "java.lang.String", MdTypeGroup.PRIMITIVE),
    BIG_DECIMAL("BigDecimal", "java.math.BigDecimal", MdTypeGroup.PRIMITIVE),
    DATE("Date", "java.util.Date", MdTypeGroup.PRIMITIVE),
    LOCAL_DATE_TIME("LocalDateTime", "java.time.LocalDateTime", MdTypeGroup.PRIMITIVE),

    ENUM("Enum", "java.lang.Enum", MdTypeGroup.PRIMITIVE),

    LIST("List", "java.util.List", MdTypeGroup.COLLECTION),
    SET("Set", "java.util.Set", MdTypeGroup.COLLECTION),
    MAP("Map", "java.util.Map", MdTypeGroup.COLLECTION),

    GENERIC("Generic", "NONE", MdTypeGroup.OBJECT),

    STRUCTURE_OBJECT("StructureObject", "NONE", MdTypeGroup.OBJECT),
    DOMAIN_OBJECT("DomainObject", "NONE", MdTypeGroup.OBJECT),
    CUSTOM_OBJECT("CustomObject", "NONE", MdTypeGroup.OBJECT),

    UNKNOWN("unknown", "NONE", MdTypeGroup.UNKNOWN);

    private final String code;
    private final String fqn;
    private final MdTypeGroup group;

    MdType(String code, String fqn, MdTypeGroup group) {
        this.code = code;
        this.fqn = fqn;
        this.group = group;
    }

    public final String getCode() {
        return this.code;
    }

    public final String getFqn() {
        return this.fqn;
    }

    public final MdTypeGroup getGroup() {
        return this.group;
    }

    public final boolean isPrimitive() {
        return this.group == MdTypeGroup.PRIMITIVE;
    }

    public final boolean isCollection() {
        return this.group == MdTypeGroup.COLLECTION;
    }

    private static final Map<String, MdType> codeMap;
    private static final Map<String, MdType> fqnMap;

    static {
        codeMap = new HashMap<>();
        fqnMap = new HashMap<>();
        for (MdType type : MdType.values()) {
            codeMap.put(type.getCode(), type);
            fqnMap.put(type.getFqn(), type);
        }
    }

    public static MdType fromCode(String code) {
        MdType mdType = codeMap.get(code);
        if (mdType != null) return mdType;
        return MdType.UNKNOWN;
    }

    public static MdType fromFqn(String fqn) {
        MdType mdType = fqnMap.get(fqn);
        if (mdType != null) return mdType;
        return MdType.UNKNOWN;
    }
}
