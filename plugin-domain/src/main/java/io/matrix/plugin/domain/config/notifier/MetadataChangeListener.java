package io.matrix.plugin.domain.config.notifier;

import io.matrix.model.module.MdModule;

import java.util.List;

public interface MetadataChangeListener {

    void handleMetadataChange(List<MdModule> modules);
}
