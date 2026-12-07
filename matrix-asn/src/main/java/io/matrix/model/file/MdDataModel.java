package io.matrix.model.file;

import io.matrix.model.MdKind;
import io.matrix.model.element.MdDataField;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class MdDataModel extends MdFile {
    private List<MdDataField> dataFields;
    private String tableName;
    private String schemaName;

    public MdDataModel() {
        super();
        setAssetType("DATA_MODEL");
    }

    @Override
    public MdKind getKind() {
        return MdKind.DATA_MODEL;
    }

}
