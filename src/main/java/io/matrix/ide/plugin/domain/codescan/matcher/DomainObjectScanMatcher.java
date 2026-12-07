package io.matrix.ide.plugin.domain.codescan.matcher;

import com.intellij.psi.PsiClass;
import io.matrix.ide.plugin.domain.codescan.model.ScanContext;
import io.matrix.model.file.MdDomainObject;

public class DomainObjectScanMatcher extends MdFileScanMatcher<MdDomainObject> {

    @Override
    public Class<MdDomainObject> getSupportClass() {
        return MdDomainObject.class;
    }

    @Override
    protected boolean matchClass(ScanContext context) {
        PsiClass psiClass = context.getClazz();
        if (psiClass == null) {
            return false;
        }
        if (psiClass.getQualifiedName() == null) {
            return false;
        }
        if (psiClass.isEnum()) {
            return false;
        }
        return true;
    }
}
