package io.matrix.plugin.domain.diff.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.List;

@Data
public class ElementGroupDiff implements IDiff {
    private String cType = "group";
    private String type;
    private String state;
    private Boolean isGroup = true;
    private List<? extends IDiff> children;

    @Override
    @JsonIgnore
    public String getCode() {
        return null;
    }
}
