package io.matrix.plugin.infra.project.convertor;

import io.matrix.plugin.domain.project.ProjectInfo;
import io.matrix.plugin.infra.project.dto.ProjectDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface ProjectInfraConvertor {
    ProjectInfraConvertor INSTANCE = Mappers.getMapper(ProjectInfraConvertor.class);

    ProjectInfo convert(ProjectDTO dto);
}
