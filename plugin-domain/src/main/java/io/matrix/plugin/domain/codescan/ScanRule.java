package io.matrix.plugin.domain.codescan;

import lombok.Data;

@Data
public class ScanRule {
    private final ScanConverter converter;
    private final ScanMatcher matcher;
}
