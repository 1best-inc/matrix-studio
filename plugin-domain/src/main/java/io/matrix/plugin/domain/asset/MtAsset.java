package io.matrix.plugin.domain.asset;

import lombok.Data;

@Data
public class MtAsset {
    private String assetCode;
    private String kind;
    private String name;
    private String description;
    private String ownerCode;
    private String ownerType;
    private String path;
    private String lang;
    private String text;
}
