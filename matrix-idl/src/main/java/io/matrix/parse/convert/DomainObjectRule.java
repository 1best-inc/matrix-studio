package io.matrix.parse.convert;

import io.matrix.annotation.MatrixAnnotations;
import io.matrix.model.file.MdDomainObject;

public class DomainObjectRule extends FileParsingRule<MdDomainObject> {

    public DomainObjectRule() {
        super(MdDomainObject.class, MatrixAnnotations.DOMAIN_OBJECT_CLASS.getSimpleName());
    }
}