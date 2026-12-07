package io.matrix.plugin.domain.diff.schema;

import io.matrix.model.MdReference;
import io.matrix.model.Metadata;

import java.util.List;
import java.util.Map;

public class ReferenceDiffSchema implements IDiffSchema {
    private MdReference reference;
    private Metadata metadata;


    public MdReference getReference() {
        return reference;
    }

    public void setReference(MdReference reference) {
        this.reference = reference;
    }

    @Override
    public Metadata getMetadata() {
        return metadata;
    }

    @Override
    public void setMetadata(Metadata metadata) {
        this.metadata = metadata;
    }

    @Override
    public void setAllMeta(Object meta) {

    }

    @Override
    public Object getAllMeta() {
        return null;
    }

    @Override
    public String fetchNodeId() {
        return "";
    }

    @Override
    public String fetchNodeName() {
        return "";
    }

    @Override
    public String fetchNodeType() {
        return "";
    }

    @Override
    public Map<String, Object> fetchSimpleAttributes() {
        return Map.of();
    }

    @Override
    public Map<String, Object> fetchCommentAttributes() {
        return Map.of();
    }

    @Override
    public Map<String, IDiffSchema> fetchCompositeAttributes() {
        return Map.of();
    }

    @Override
    public Map<String, List<IDiffSchema>> fetchCompositeListAttributes() {
        return Map.of();
    }
}
