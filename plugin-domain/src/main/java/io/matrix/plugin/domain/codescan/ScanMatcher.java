package io.matrix.plugin.domain.codescan;

public interface ScanMatcher<T> {
    boolean match(T context);
}
