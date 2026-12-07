package io.matrix.plugin.domain.config.convertor;

import io.matrix.plugin.domain.config.model.ModuleConfig;
import io.matrix.model.module.MdModule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Mapper
public interface ModuleConfigConverter {
    ModuleConfigConverter INSTANCE = Mappers.getMapper(ModuleConfigConverter.class);

    List<ModuleConfig> toList(Collection<MdModule> modules);

    @Mapping(target = "packages", ignore = true)
    @Mapping(target = "module", ignore = true)
    @Mapping(target = "code", source = "name")
    @Mapping(target = "layer", ignore = true)
    ModuleConfig toModuleConfig(MdModule module);

    default List<MdModule> toMdModuleList(Collection<ModuleConfig> source) {
        if (source == null) {
            return Collections.emptyList();
        }
        return source.stream()
                .map(ModuleConfig::getModule)
                .collect(Collectors.toList());
    }

    default boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
}
