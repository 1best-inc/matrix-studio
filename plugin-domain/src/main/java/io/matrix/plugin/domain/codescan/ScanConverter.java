package io.matrix.plugin.domain.codescan;

public interface ScanConverter<T> {

    void scan(T context);
}
