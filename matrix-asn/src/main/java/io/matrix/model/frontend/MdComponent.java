package io.matrix.model.frontend;

import io.matrix.model.MdKind;
import io.matrix.model.file.MdFile;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class MdComponent extends MdResource {
    public MdComponent() {
        setAssetType("UI_COMPONENT");
    }

    @Override
    public MdKind getKind() {
        return MdKind.UI_COMPONENT;
    }
}
