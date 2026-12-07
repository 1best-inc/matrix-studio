package io.matrix.model.file;

import io.matrix.annotation.CompileUnit;
import io.matrix.model.MdKind;
import io.matrix.model.element.MdAnnotation;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
@EqualsAndHashCode(callSuper = false, of = {"assetType"})
public class MdCompileUnit extends MdFile {
    private String table;
    private String entity;

    @Override
    public MdKind getKind() {
        return MdKind.COMPILE_UNIT;
    }

    @Override
    public String getPrimaryAnnotation() {
        return CompileUnit.class.getSimpleName();
    }

    @Override
    public void setPrimaryAnnotation(MdAnnotation annotation) {
        super.setPrimaryAnnotation(annotation);
        if (assetType == null) {
            this.assetType = annotation.getProperty("type");
        }
        if (this.getDomainCode() == null) {
            this.setDomainCode(annotation.getProperty("domain"));
        }
        this.entity = annotation.getProperty("entity");
        this.table = annotation.getProperty("table");
    }
}
