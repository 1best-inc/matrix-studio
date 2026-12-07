package io.matrix.plugin.domain.asset;

import java.util.List;

public interface MtAssetGateway {

    List<MtAsset> getAll(String ownerCode);

    MtAsset pushAsset(MtAsset asset);
}
