package io.matrix.ide.plugin.domain.codescan.convert;

import io.matrix.model.file.MdApplicationService;

public class ApplicationServiceScanConverter extends MdFileScanConverter<MdApplicationService> {

    @Override
    protected Class<MdApplicationService> getSupportClass() {
        return MdApplicationService.class;
    }
}
