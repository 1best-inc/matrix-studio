package io.matrix.parse.convert;

import io.matrix.annotation.MatrixAnnotations;
import io.matrix.model.file.MdCompileUnit;
import io.matrix.parse.ParsingContext;

public class CommandRule extends FileParsingRule<MdCompileUnit> {

    public CommandRule() {
        super(MdCompileUnit.class, MatrixAnnotations.COMMAND_CLASS.getSimpleName());
    }

    @Override
    protected MdCompileUnit createInstance(ParsingContext context) {
        MdCompileUnit cu = new MdCompileUnit();
        cu.setAssetType("COMMAND");
        return cu;
    }
}