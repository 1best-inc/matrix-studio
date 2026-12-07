package io.matrix.model.element;

import io.matrix.model.MdAnnotator;
import io.matrix.model.MdExtInfo;
import io.matrix.model.MetaContext;
import io.matrix.model.Metadata;
import io.matrix.model.file.MdFile;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
public abstract class MdElement implements Metadata, MdAnnotator {
    private String name;
    private String displayName;
    private String description;
    private String codeName;
    private MdFile owner;
    private Metadata ownerMeta;
    private MdExtInfo ext;
    private List<MdAnnotation> annotations = new ArrayList<>();

    public final Metadata getOwnerMeta() {
        return ownerMeta == null ? owner : ownerMeta;
    }

    public final void setOwnerMeta(Metadata metadata) {
        if (metadata instanceof MdFile) {
            MdFile mdFile = (MdFile) metadata;
            this.owner = mdFile;
            this.ownerMeta = null;
        } else {
            this.ownerMeta = metadata;
        }
    }

    public String getDisplayName() {
        return displayName == null ? name : displayName;
    }

    public String getDescription() {
        return description == null ? getDisplayName() : description;
    }

    public String getCodeName() {
        return codeName == null ? name : codeName;
    }

    @Override
    public String getGlobalId() {
        Metadata metadata = getOwnerMeta();
        if (metadata != null) {
            String globalId = metadata.getGlobalId();
            if (globalId != null) {
                return String.format("%s/#/#/%s/%s", globalId, getKind().getCode(), getName());
            }
        }
        return null;
    }

    @Override
    public void updateContext(MetaContext context) {
        MdFile file = getOwner();
        if (file != null) {
            file.updateContext(context);
        }
    }
}
