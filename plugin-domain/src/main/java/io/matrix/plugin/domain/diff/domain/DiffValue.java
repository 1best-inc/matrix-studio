package io.matrix.plugin.domain.diff.domain;

import lombok.Data;

@Data
public class DiffValue {
    private Object before;
    private Object after;
}
