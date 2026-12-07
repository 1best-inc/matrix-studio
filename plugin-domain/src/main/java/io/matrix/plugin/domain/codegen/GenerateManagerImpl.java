package io.matrix.plugin.domain.codegen;

import io.matrix.plugin.domain.metadata.MetadataManager;
import io.matrix.model.file.MdFile;

import java.util.Map;

public abstract class GenerateManagerImpl implements GenerateManager {
    private final MetadataManager metadataManager;

    protected GenerateManagerImpl(MetadataManager metadataManager) {
        this.metadataManager = metadataManager;
    }
}
