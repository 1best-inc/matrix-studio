package io.matrix.plugin.infra.asset.request;

import io.matrix.plugin.domain.asset.MtAsset;
import lombok.Data;

@Data
public class PushAssetReq {
    private String ownerCode;
    private String kind;
    private String name;
    private String description;
    private String path;
    private String lang;
    private String text;

    public static PushAssetReq of(MtAsset asset) {
        PushAssetReq req = new PushAssetReq();
        if (asset == null) {
            return req;
        }
        req.setOwnerCode(asset.getOwnerCode());
        req.setKind(asset.getKind());
        req.setName(asset.getName());
        req.setDescription(asset.getDescription());
        req.setPath(asset.getPath());
        req.setLang(asset.getLang());
        req.setText(asset.getText());
        return req;
    }
}
