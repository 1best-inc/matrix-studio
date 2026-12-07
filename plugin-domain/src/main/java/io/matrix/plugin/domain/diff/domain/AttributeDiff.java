package io.matrix.plugin.domain.diff.domain;

import lombok.Data;

@Data
public class AttributeDiff implements IDiff {
    private String cType = "attribute";
    private String type;
    private String state;
    private String code;
    private Object before;
    private Object after;
}
