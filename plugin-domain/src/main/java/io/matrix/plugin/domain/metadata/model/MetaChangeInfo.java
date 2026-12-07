package io.matrix.plugin.domain.metadata.model;

import io.matrix.model.Metadata;
import lombok.Data;

@Data
public class MetaChangeInfo {
    private final Metadata metadata;
    private final MetaChangeType changeType;
}
