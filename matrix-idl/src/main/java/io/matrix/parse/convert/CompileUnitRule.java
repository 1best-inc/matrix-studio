package io.matrix.parse.convert;

import io.matrix.annotation.MatrixAnnotations;
import io.matrix.model.file.MdCompileUnit;

public class CompileUnitRule extends FileParsingRule<MdCompileUnit> {

    public CompileUnitRule() {
        super(MdCompileUnit.class, MatrixAnnotations.ASSET_CLASS.getSimpleName());
    }
}
