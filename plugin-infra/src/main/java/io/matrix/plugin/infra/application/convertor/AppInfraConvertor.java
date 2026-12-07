package io.matrix.plugin.infra.application.convertor;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface AppInfraConvertor {
    AppInfraConvertor INSTANCE = Mappers.getMapper(AppInfraConvertor.class);
}
