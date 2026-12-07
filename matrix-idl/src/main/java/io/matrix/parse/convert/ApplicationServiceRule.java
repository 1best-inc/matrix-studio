package io.matrix.parse.convert;

import io.matrix.annotation.MatrixAnnotations;
import io.matrix.model.file.MdApplicationService;

public class ApplicationServiceRule extends FileParsingRule<MdApplicationService> {

    public ApplicationServiceRule() {
        super(MdApplicationService.class, MatrixAnnotations.APPLICATION_SERVICE_CLASS.getSimpleName());
    }
}