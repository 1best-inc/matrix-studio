package io.matrix.plugin.infra.asset;

import io.matrix.plugin.domain.asset.MtAsset;
import io.matrix.plugin.domain.asset.MtAssetGateway;
import io.matrix.plugin.infra.asset.convertor.AssetInfraConvertor;
import io.matrix.plugin.infra.asset.dto.AssetDTO;
import io.matrix.plugin.infra.asset.request.ListAssetReq;
import io.matrix.plugin.infra.asset.request.PushAssetReq;
import io.matrix.plugin.infra.http.ClientManager;
import io.matrix.plugin.infra.http.ExecuteGqlReq;

import java.util.List;
import java.util.function.Function;

public abstract class AssetInfraGateway implements MtAssetGateway {
    private final AssetInfraConvertor convertor = AssetInfraConvertor.INSTANCE;
    private final ClientManager clientManager;

    public AssetInfraGateway(ClientManager clientManager) {
        this.clientManager = clientManager;
    }

    @Override
    public List<MtAsset> getAll(String ownerCode) {
        ExecuteGqlReq req = clientManager.of("listAsset");
        req.putVariable("input", ListAssetReq.of(ownerCode));
        Function<AssetDTO, MtAsset> mapper = convertor::toMtAsset;
        return clientManager.executeList(req, "listAsset", AssetDTO.class, mapper);
    }

    @Override
    public MtAsset pushAsset(MtAsset asset) {
        ExecuteGqlReq req = clientManager.of("pushAsset");
        req.putVariable("input", PushAssetReq.of(asset));
        Function<AssetDTO, MtAsset> mapper = convertor::toMtAsset;
        return clientManager.executeOne(req, "pushAsset", AssetDTO.class, mapper);
    }
}
