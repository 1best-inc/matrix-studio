package io.matrix.plugin.domain.diff.schema;

import io.matrix.model.MdReference;
import io.matrix.model.Metadata;
import io.matrix.model.element.*;
import io.matrix.model.file.MdFile;

import java.util.*;

import lombok.Data;

@Data
public class ElementDiffSchema implements IDiffSchema {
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
        if(metadata instanceof MdFile mdFile) {
            return mdFile.getQname();
        }
        return null;
    }

    @Override
    public String fetchNodeName() {
        if(metadata instanceof MdFile mdFile) {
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
        Metadata element = this.getMetadata();
        HashMap<String, Object> result = new LinkedHashMap<>();
        if (element instanceof MdField mdField) {
            result.put("displayName", mdField.getDisplayName());
            result.put("description", mdField.getDescription());
        } else if (element instanceof MdMethod mdMethod) {
            result.put("displayName", mdMethod.getDisplayName());
            result.put("description", mdMethod.getDescription());
        } else if (element instanceof MdInput mdInput) {
            result.put("displayName", mdInput.getDisplayName());
            result.put("description", mdInput.getDescription());
            result.put("required", mdInput.isRequired());
        } else if (element instanceof MdOutput mdOutput) {
            result.put("description", mdOutput.getDescription());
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
        Metadata element = this.getMetadata();
        HashMap<String, List<IDiffSchema>> map = new LinkedHashMap<>();
        if (element instanceof MdMethod mdMethod) {
            this.setInputSchemaList(map, mdMethod.getInputs());
            this.setOutputSchemaList(map, mdMethod.getOutput());
        }
        return map;
    }

    private void setReferenceSchemaList(HashMap<String, List<IDiffSchema>> map, List<MdReference> refs) {
        List<IDiffSchema> referenceSchemaList = new ArrayList<>();
        if (refs != null) {
            for(MdReference ref : refs) {
                ReferenceDiffSchema referenceSchema = new ReferenceDiffSchema();
                referenceSchema.setReference(ref);
                referenceSchemaList.add(referenceSchema);
            }
        }
        map.put("extension_point_ref", referenceSchemaList);
    }

    private void setOutputSchemaList(HashMap<String, List<IDiffSchema>> map, MdOutput output) {
        List<IDiffSchema> inputSchemaList = new ArrayList<>();
        if (output != null) {
            ElementDiffSchema inputSchema = new ElementDiffSchema();
            inputSchema.setMetadata(output);
            inputSchemaList.add(inputSchema);
        }
        map.put("output-method-parameter", inputSchemaList);
    }

    private void setInputSchemaList(HashMap<String, List<IDiffSchema>> map, List<MdInput> inputParameterList) {
        List<IDiffSchema> inputSchemaList = new ArrayList<>();
        if (inputParameterList != null) {
            for(MdInput it : inputParameterList) {
                ElementDiffSchema inputSchema = new ElementDiffSchema();
                inputSchema.setMetadata(it);
                inputSchemaList.add(inputSchema);
            }
        }
        map.put("input-method-parameter", inputSchemaList);
    }
}
