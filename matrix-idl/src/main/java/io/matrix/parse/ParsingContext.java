package io.matrix.parse;

import com.fasterxml.jackson.databind.JsonNode;
import io.matrix.avro.AvroElement;
import io.matrix.avro.ElementKind;
import io.matrix.model.Metadata;
import lombok.Data;

import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Map;

@Data
public class ParsingContext {
    private final AvroElement element;
    private final Metadata parent;

    public static ParsingContext of(AvroElement element, Metadata parent) {
        return new ParsingContext(element, parent);
    }

    public static ParsingContext of(AvroElement element) {
        return new ParsingContext(element, null);
    }

    public ElementKind getKind() {
        return element.getKind();
    }

    public <E extends AvroElement> E getElement() {
        return (E) element;
    }

    public Map<String, List<JsonNode>> getAllProps() {
        return element.getAllProps();
    }

    public String getUnique(String... names) {
        String foundName = null;
        Map<String, List<JsonNode>> props = getAllProps();
        for (String name : names) {
            if (props.containsKey(name)) {
                if (foundName != null) {
                    throw new IllegalArgumentException("Multiple annotations found: " + foundName + ", " + name);
                }
                foundName = name;
            }
        }
        return foundName;
    }

    public String getUnique(Class<? extends Annotation>... annotations) {
        String foundName = null;
        Map<String, List<JsonNode>> props = getAllProps();
        for (Class<? extends Annotation> annotation : annotations) {
            String name = annotation.getSimpleName();
            if (props.containsKey(name)) {
                if (foundName != null) {
                    throw new IllegalArgumentException("Multiple annotations found: " + foundName + ", " + name);
                }
                foundName = name;
            }
        }
        return foundName;
    }
}
