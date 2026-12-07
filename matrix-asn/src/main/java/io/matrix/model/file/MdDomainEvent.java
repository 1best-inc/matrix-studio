package io.matrix.model.file;

import io.matrix.annotation.DomainEvent;
import io.matrix.model.MdKind;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class MdDomainEvent extends MdFile {
    public MdDomainEvent() {
        setAssetType("DOMAIN_EVENT");
    }

    @Override
    public MdKind getKind() {
        return MdKind.DOMAIN_EVENT;
    }

    @Override
    public String getPrimaryAnnotation() {
        return DomainEvent.class.getSimpleName();
    }
}
