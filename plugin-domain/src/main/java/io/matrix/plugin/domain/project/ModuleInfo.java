package io.matrix.plugin.domain.project;

import io.matrix.model.MetaLayer;
import lombok.Data;

@Data
public class ModuleInfo {
    private String name;
    private MetaLayer layer;
}
