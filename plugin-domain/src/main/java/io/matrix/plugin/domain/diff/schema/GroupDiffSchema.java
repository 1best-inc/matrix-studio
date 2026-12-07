package io.matrix.plugin.domain.diff.schema;

import io.matrix.model.MdKind;
import io.matrix.model.Metadata;
import io.matrix.model.file.*;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Data
public class GroupDiffSchema implements IDiffSchema {
    private MdKind mdKind;
    private Metadata metadata;
    private Object allMetas;

    @Override
    public void setAllMeta(Object meta) {
        this.allMetas = meta;
    }

    @Override
    public Object getAllMeta() {
        return this.allMetas;
    }

    @Override
    public String fetchNodeId() {
        if (metadata instanceof MdFile mdFile) {
            return mdFile.getQname();
        }
        return null;
    }

    @Override
    public String fetchNodeName() {
        if (metadata instanceof MdFile mdFile) {
            return mdFile.getName();
        }
        return "";
    }

    @Override
    public String fetchNodeType() {
        return metadata.getKind().getCode();
    }

    @Override
    public Map<String, Object> fetchSimpleAttributes() {
        Metadata meta = this.getMetadata();
        Map<String, Object> result = new LinkedHashMap<>();
        if (meta instanceof MdFile mdFile) {
            result.put("displayName", mdFile.getDisplayName());
            result.put("description", mdFile.getDescription());
        }
        if (meta instanceof MdDomainObject mdDomainObject) {
            result.put("objectType", mdDomainObject.getObjectType());
            result.put("root", mdDomainObject.isRoot());
        } else if (meta instanceof MdDataModel mdDataModel) {
            result.put("tableName", mdDataModel.getTableName());
        } else if (meta instanceof MdDomainEventConsumer mdDomainEventConsumer) {
            result.put("event-reference-str-name", mdDomainEventConsumer.getStructureObjectRef());
            result.put("event-reference-str-namespace", mdDomainEventConsumer.getStructureObjectRef().getNamespace());
        } else if (meta instanceof MdCompileUnit mdStructureObject) {

        }
        return result;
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
