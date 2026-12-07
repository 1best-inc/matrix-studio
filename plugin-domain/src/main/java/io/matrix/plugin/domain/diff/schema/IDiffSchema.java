package io.matrix.plugin.domain.diff.schema;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.matrix.model.Metadata;

import java.util.List;
import java.util.Map;

public interface IDiffSchema {

    Metadata getMetadata();

    void setMetadata(Metadata metadata);

    void setAllMeta(Object meta);

    Object getAllMeta();

    @JsonIgnore
    String fetchNodeId();

    String fetchNodeName();

    @JsonIgnore
    String fetchNodeType();

    @JsonIgnore
    Map<String, Object> fetchSimpleAttributes();

    @JsonIgnore
    Map<String, Object> fetchCommentAttributes();

    @JsonIgnore
    Map<String, IDiffSchema> fetchCompositeAttributes();

    @JsonIgnore
    Map<String, List<IDiffSchema>> fetchCompositeListAttributes();
}
