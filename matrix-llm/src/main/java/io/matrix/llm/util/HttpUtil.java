package io.matrix.llm.util;

public class HttpUtil {

    public static String ensureEndsWithSlash(String url) {
        return url.endsWith("/") ? url : url + "/";
    }
}
