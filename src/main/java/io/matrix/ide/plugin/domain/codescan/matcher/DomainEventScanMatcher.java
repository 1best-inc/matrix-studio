package io.matrix.ide.plugin.domain.codescan.matcher;


import io.matrix.model.file.MdDomainEvent;

public class DomainEventScanMatcher extends MdFileScanMatcher<MdDomainEvent> {

    @Override
    public Class<MdDomainEvent> getSupportClass() {
        return MdDomainEvent.class;
    }
}
