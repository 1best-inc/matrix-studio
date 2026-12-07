package io.matrix.plugin.domain.codescan;

import io.matrix.model.Metadata;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MergeResult {
    private final List<Metadata> mergedList = new ArrayList<>();
    private final List<Metadata> newList = new ArrayList<>();
    private final List<Metadata> deleteList = new ArrayList<>();
}
