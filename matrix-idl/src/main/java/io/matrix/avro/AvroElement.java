package io.matrix.avro;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;

public interface AvroElement {

    default ElementKind getKind() {
        return ElementKind.OTHER;
    }

    Map<String, List<JsonNode>> getAllProps();

    void addProp(String name, Object value);

    default <T> T as() {
        return (T) this;
    }
}
