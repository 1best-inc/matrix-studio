package io.matrix.ide.plugin.domain.codescan.convert;

import io.matrix.model.file.MdBizCapacityService;

public class BizCapacityServiceScanConverter extends MdFileScanConverter<MdBizCapacityService> {

    @Override
    protected Class<MdBizCapacityService> getSupportClass() {
        return MdBizCapacityService.class;
    }
}
