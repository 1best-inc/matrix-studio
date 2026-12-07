package io.matrix.ide.plugin.domain.codescan.convert;

import io.matrix.model.file.MdDomainService;

public class DomainServiceScanConverter extends MdFileScanConverter<MdDomainService> {

    @Override
    protected Class<MdDomainService> getSupportClass() {
        return MdDomainService.class;
    }
}
