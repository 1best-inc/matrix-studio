package io.matrix.ide.plugin.domain.codescan.convert;

import io.matrix.model.file.MdDomainEvent;

public class DomainEventScanConverter extends MdFileScanConverter<MdDomainEvent> {

    @Override
    protected Class<MdDomainEvent> getSupportClass() {
        return MdDomainEvent.class;
    }
}
