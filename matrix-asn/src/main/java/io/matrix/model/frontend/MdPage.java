package io.matrix.model.frontend;

import io.matrix.model.MdKind;
import io.matrix.model.file.MdFile;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class MdPage extends MdComponent {
    private String layout;

    public MdPage() {
        setAssetType("UI_PAGE");
    }

    @Override
    public MdKind getKind() {
        return MdKind.UI_PAGE;
    }
}
