package io.matrix.ide.plugin.domain.codescan.convert;

import io.matrix.model.file.MdDomainEventConsumer;

public class DomainEventConsumerScanConverter extends MdFileScanConverter<MdDomainEventConsumer> {

    @Override
    protected Class<MdDomainEventConsumer> getSupportClass() {
        return MdDomainEventConsumer.class;
    }
}
