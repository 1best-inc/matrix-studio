package io.matrix.parse.convert;

import io.matrix.annotation.MatrixAnnotations;
import io.matrix.model.file.MdDomainEvent;

public class DomainEventRule extends FileParsingRule<MdDomainEvent> {

    public DomainEventRule() {
        super(MdDomainEvent.class, MatrixAnnotations.DOMAIN_EVENT_CLASS.getSimpleName());
    }
}