package io.matrix.ide.plugin.domain.codescan.matcher;

import io.matrix.model.file.MdDomainService;

public class DomainServiceScanMatcher extends MdFileScanMatcher<MdDomainService> {

    @Override
    public Class<MdDomainService> getSupportClass() {
        return MdDomainService.class;
    }
}
