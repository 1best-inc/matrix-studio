package io.matrix.model.file;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
public enum OriginType {
    PLATFORM,
    CODE,
    FAKE,
    UNKNOWN;

    public static OriginType from(String code) {
        return Enum.valueOf(OriginType.class, code);
    }

    public String getCode() {
        return name();
    }
}
