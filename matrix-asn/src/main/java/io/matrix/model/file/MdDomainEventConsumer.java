package io.matrix.model.file;

import io.matrix.annotation.DomainEventConsumer;
import io.matrix.model.MdKind;
import io.matrix.model.MdReference;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class MdDomainEventConsumer extends MdFile {
    private MdReference domainEventRef;
    private String domainVersion;
    private String source;
    private MdReference structureObjectRef;

    public MdDomainEventConsumer() {
        super();
        setAssetType("DOMAIN_EVENT_CONSUMER");
    }

    @Override
    public MdKind getKind() {
        return MdKind.DOMAIN_EVENT_CONSUMER;
    }

    @Override
    public String getPrimaryAnnotation() {
        return DomainEventConsumer.class.getSimpleName();
    }
}
