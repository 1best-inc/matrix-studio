package io.matrix.parse.convert;

import io.matrix.annotation.MatrixAnnotations;
import io.matrix.model.file.MdCompileUnit;
import io.matrix.parse.ParsingContext;

public class QueryRule extends FileParsingRule<MdCompileUnit> {

    public QueryRule() {
        super(MdCompileUnit.class, MatrixAnnotations.QUERY_CLASS.getSimpleName());
    }

    @Override
    protected MdCompileUnit createInstance(ParsingContext context) {
        MdCompileUnit cu = new MdCompileUnit();
        cu.setAssetType("QUERY");
        return cu;
    }
}