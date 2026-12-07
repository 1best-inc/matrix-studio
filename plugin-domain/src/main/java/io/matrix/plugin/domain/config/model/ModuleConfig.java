package io.matrix.plugin.domain.config.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.matrix.model.MetaLayer;
import io.matrix.model.module.MdModule;
import lombok.Data;

import java.util.List;

@Data
public class ModuleConfig {
    private String code;
    @JsonIgnore
    private MdModule module;
    private MetaLayer layer;
    private List<String> packages;

    public MdModule getModule() {
        if (module == null) {
            module = new MdModule();
            module.setName(code);
        }
        return module;
    }
}
