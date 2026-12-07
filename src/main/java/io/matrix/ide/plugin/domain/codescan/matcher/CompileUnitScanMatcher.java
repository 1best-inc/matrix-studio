package io.matrix.ide.plugin.domain.codescan.matcher;

import io.matrix.model.file.MdCompileUnit;

public class CompileUnitScanMatcher extends MdFileScanMatcher<MdCompileUnit> {

    @Override
    public Class<MdCompileUnit> getSupportClass() {
        return MdCompileUnit.class;
    }
}
