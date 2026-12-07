package io.matrix.ide.plugin.domain.codescan.matcher;


import io.matrix.model.file.MdApplicationService;

public class ApplicationServiceScanMatcher extends MdFileScanMatcher<MdApplicationService> {

    @Override
    public Class<MdApplicationService> getSupportClass() {
        return MdApplicationService.class;
    }
}
