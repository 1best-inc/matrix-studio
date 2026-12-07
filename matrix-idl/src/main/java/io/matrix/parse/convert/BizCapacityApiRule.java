package io.matrix.parse.convert;

import io.matrix.annotation.MatrixAnnotations;
import io.matrix.model.file.MdBizCapacityService;

public class BizCapacityApiRule extends FileParsingRule<MdBizCapacityService> {

    public BizCapacityApiRule() {
        super(MdBizCapacityService.class, MatrixAnnotations.BIZ_CAPACITY_API_CLASS.getSimpleName());
    }
}