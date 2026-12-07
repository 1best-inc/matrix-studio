package io.matrix.ide.plugin.domain.codescan.matcher;

import com.intellij.psi.PsiClass;
import io.matrix.ide.plugin.domain.codescan.model.ScanContext;
import io.matrix.model.file.MdEnumObject;

public class DomainEnumScanMatcher extends MdFileScanMatcher<MdEnumObject> {

    @Override
    public Class<MdEnumObject> getSupportClass() {
        return MdEnumObject.class;
    }

    @Override
    protected boolean matchClass(ScanContext context) {
        PsiClass psiClass = context.getClazz();
        if (psiClass == null) {
            return false;
        }
        if (!psiClass.isEnum()) {
            return false;
        }
        return true;
    }
}
