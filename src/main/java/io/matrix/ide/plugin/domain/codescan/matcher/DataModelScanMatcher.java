package io.matrix.ide.plugin.domain.codescan.matcher;


import io.matrix.model.file.MdDataModel;

public class DataModelScanMatcher extends MdFileScanMatcher<MdDataModel> {

    @Override
    public Class<MdDataModel> getSupportClass() {
        return MdDataModel.class;
    }
}
