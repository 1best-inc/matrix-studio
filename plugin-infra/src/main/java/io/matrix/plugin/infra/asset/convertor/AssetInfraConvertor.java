package io.matrix.plugin.infra.asset.convertor;

import io.matrix.plugin.domain.asset.MtAsset;
import io.matrix.plugin.infra.asset.dto.AssetDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface AssetInfraConvertor {
    AssetInfraConvertor INSTANCE = Mappers.getMapper(AssetInfraConvertor.class);

    MtAsset toMtAsset(AssetDTO dto);
}
