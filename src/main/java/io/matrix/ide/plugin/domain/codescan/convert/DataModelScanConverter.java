package io.matrix.ide.plugin.domain.codescan.convert;

import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiField;
import io.matrix.ide.plugin.domain.codescan.model.ScanContext;
import io.matrix.ide.plugin.psi.PsiIgnore;
import io.matrix.ide.plugin.psi.PsiMetaMapper;
import io.matrix.model.element.MdDataField;
import io.matrix.model.file.MdDataModel;
import io.matrix.model.file.MdFile;

import java.util.ArrayList;
import java.util.List;

public class DataModelScanConverter extends MdFileScanConverter<MdDataModel> {

    @Override
    protected Class<MdDataModel> getSupportClass() {
        return MdDataModel.class;
    }

    @Override
    protected boolean needScanMethods(ScanContext context, MdFile meta) {
        return false;
    }

    protected void convertFields(ScanContext context, PsiClass psiClass, MdDataModel meta) {
        PsiField[] psiFields = psiClass.getFields();
        List<MdDataField> dataFields = new ArrayList<>();
        for(PsiField psiField : psiFields) {
            if (PsiIgnore.isIgnore(psiField, true)) {
                continue;
            }
            MdDataField mdField = PsiMetaMapper.convertDataField(psiField, false);
            if (mdField != null) {
                dataFields.add(mdField);
                meta.addField(mdField);
            }
        }
        meta.setDataFields(dataFields);
    }
}
