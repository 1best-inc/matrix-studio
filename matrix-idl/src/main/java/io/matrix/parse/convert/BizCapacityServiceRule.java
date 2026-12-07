package io.matrix.parse.convert;

import io.matrix.annotation.MatrixAnnotations;
import io.matrix.model.file.MdBizCapacityService;

public class BizCapacityServiceRule extends FileParsingRule<MdBizCapacityService> {

    public BizCapacityServiceRule() {
        super(MdBizCapacityService.class, MatrixAnnotations.BIZ_CAPACITY_SERVICE_CLASS.getSimpleName());
    }
}