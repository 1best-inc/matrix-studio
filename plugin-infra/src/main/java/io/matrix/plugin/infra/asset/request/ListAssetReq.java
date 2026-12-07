package io.matrix.plugin.infra.asset.request;

import lombok.Data;

@Data
public class ListAssetReq {
    private String ownerCode;

    public static ListAssetReq of(String ownerCode) {
        ListAssetReq req = new ListAssetReq();
        req.setOwnerCode(ownerCode);
        return req;
    }
}
