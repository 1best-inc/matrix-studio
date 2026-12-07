package io.matrix.plugin.domain.diff.domain;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "cType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = AttributeDiff.class, name = "attribute"),
        @JsonSubTypes.Type(value = ElementGroupDiff.class, name = "group"),
        @JsonSubTypes.Type(value = ElementDiff.class, name = "element")
})
public interface IDiff {
    String getType();

    void setType(String var1);

    String getState();

    void setState(String var1);

    String getCode();
}
