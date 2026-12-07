package io.matrix.plugin.domain.diff.domain;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ElementDiff implements IDiff {
    private String cType = "element";
    private String type;
    private String state;
    private String code;
    private Map<String, DiffValue> comment;
    private Boolean isGroup = false;
    private List<? extends IDiff> children;
}
