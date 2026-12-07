package io.matrix.parse.convert;

import io.matrix.annotation.MatrixAnnotations;
import io.matrix.model.file.MdDomainService;

public class DomainServiceRule extends FileParsingRule<MdDomainService> {

    public DomainServiceRule() {
        super(MdDomainService.class, MatrixAnnotations.DOMAIN_SERVICE_CLASS.getSimpleName());
    }
}
