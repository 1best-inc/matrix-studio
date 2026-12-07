package io.matrix.model.file;

import io.matrix.annotation.DomainObject;
import io.matrix.annotation.DomainObjectType;
import io.matrix.model.MdKind;
import io.matrix.model.MdReference;
import io.matrix.model.element.MdAnnotation;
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
public class MdDomainObject extends MdFile {
    private MdReference extend;
    private DomainObjectType objectType;

    public MdDomainObject() {
        setAssetType("DOMAIN_OBJECT");
    }

    public boolean isRoot() {
        return objectType == DomainObjectType.AGGREGATE_ROOT;
    }

    @Override
    public MdKind getKind() {
        return MdKind.DOMAIN_OBJECT;
    }

    public boolean isValueObject() {
        return DomainObjectType.VALUE_OBJECT.equals(objectType);
    }

    @Override
    public String getPrimaryAnnotation() {
        return DomainObject.class.getSimpleName();
    }

    public void setPrimaryAnnotation(MdAnnotation annotation) {
        super.setPrimaryAnnotation(annotation);
        this.objectType = DomainObjectType.of(annotation.getProperty("type"));
        setAssetType(objectType.getAssetType());
    }
}
