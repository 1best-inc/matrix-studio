package io.matrix.model.frontend;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class MdResource extends MdFrontendElement {
    protected String assetType;
}
