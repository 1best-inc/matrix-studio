package io.matrix.parse.convert;

import io.matrix.annotation.MatrixAnnotations;
import io.matrix.model.file.MdDomainEventConsumer;

public class DomainEventConsumerRule extends FileParsingRule<MdDomainEventConsumer> {

    public DomainEventConsumerRule() {
        super(MdDomainEventConsumer.class, MatrixAnnotations.DOMAIN_EVENT_CONSUMER_CLASS.getSimpleName());
    }
}