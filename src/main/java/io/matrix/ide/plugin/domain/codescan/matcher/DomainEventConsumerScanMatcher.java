package io.matrix.ide.plugin.domain.codescan.matcher;


import io.matrix.model.file.MdDomainEventConsumer;

public class DomainEventConsumerScanMatcher extends MdFileScanMatcher<MdDomainEventConsumer> {

    @Override
    public Class<MdDomainEventConsumer> getSupportClass() {
        return MdDomainEventConsumer.class;
    }
}
