package io.matrix.model.file;

import io.matrix.annotation.DomainService;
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
public class MdDomainService extends MdFile {
    public MdDomainService() {
        setAssetType("DOMAIN_SERVICE");
    }

    @Override
    public MdKind getKind() {
        return MdKind.DOMAIN_SERVICE;
    }

    @Override
    public String getPrimaryAnnotation() {
        return DomainService.class.getSimpleName();
    }
}
