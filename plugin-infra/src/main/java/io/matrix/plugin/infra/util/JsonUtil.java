package io.matrix.plugin.infra.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

public class JsonUtil {
    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public static <T> T convertValue(Object fromValue, Class<T> toValueType) {
        if (fromValue == null) return null;
        return mapper.convertValue(fromValue, toValueType);
    }
    
    public static <T> List<T> convertList(Object fromValue, Class<T> elementType) {
        if (fromValue == null) return null;
        return mapper.convertValue(fromValue, mapper.getTypeFactory().constructCollectionType(List.class, elementType));
    }

    public static ObjectMapper getMapper() {
        return mapper;
    }
}
