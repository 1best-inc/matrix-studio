package io.matrix.plugin.infra;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.matrix.plugin.infra.util.JsonUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * GraphQL standard response structure
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class Result implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Response data payload (Map of operation name to result)
     */
    @JsonIgnore
    private Map<String, Object> data = new HashMap<>();

    /**
     * Errors list
     */
    private List<GraphqlError> errors;

    /**
     * Extension metadata
     */
    private Map<String, Object> extensions;

    @JsonAnySetter
    public void handleUnknown(String key, Object value) {
        data.put(key, value);
    }

    public boolean isSuccess() {
        return errors == null || errors.isEmpty();
    }

    /**
     * Deserialize the result of a specific operation to a target type
     * @param key The operation alias or name
     * @param clazz The target class
     * @return The deserialized object
     */
    public <T> T getData(String key, Class<T> clazz) {
        if (!data.containsKey(key)) {
            return null;
        }
        return JsonUtil.convertValue(data.get(key), clazz);
    }

    /**
     * Deserialize the result of a specific operation to a list of target types
     * @param key The operation alias or name
     * @param clazz The target element class
     * @return The deserialized list
     */
    public <T> List<T> getList(String key, Class<T> clazz) {
        if (!data.containsKey(key)) {
            return null;
        }
        return JsonUtil.convertList(data.get(key), clazz);
    }

    public static Result ofSuccess(Map<String, Object> data) {
        Result result = new Result();
        result.setData(data);
        return result;
    }

    public static Result ofFailure(List<GraphqlError> errors) {
        Result result = new Result();
        result.setErrors(errors);
        return result;
    }

    public static Result ofFailure(String errorMessage) {
        GraphqlError error = new GraphqlError();
        error.setMessage(errorMessage);
        return ofFailure(Collections.singletonList(error));
    }

    @Data
    public static class GraphqlError implements Serializable {
        private static final long serialVersionUID = 1L;

        private String message;
        private List<Location> locations;
        private List<Object> path;
        private Map<String, Object> extensions;
    }

    @Data
    public static class Location implements Serializable {
        private static final long serialVersionUID = 1L;

        private int line;
        private int column;
    }
}
