package io.matrix.plugin.infra.util;

public class StringUtil {
    public static boolean isNotBlank(String value) {
        return null != value && !value.isEmpty();
    }
}
