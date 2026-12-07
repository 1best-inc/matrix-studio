package io.matrix.ide.plugin.domain.codescan.matcher;


import io.matrix.model.file.MdBizCapacityService;

public class BizCapacityServiceScanMatcher extends MdFileScanMatcher<MdBizCapacityService> {

    @Override
    public Class<MdBizCapacityService> getSupportClass() {
        return MdBizCapacityService.class;
    }
}
