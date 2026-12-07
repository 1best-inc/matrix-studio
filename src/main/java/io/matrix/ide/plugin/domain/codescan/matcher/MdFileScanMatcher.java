package io.matrix.ide.plugin.domain.codescan.matcher;

import cn.hutool.core.collection.CollUtil;
import com.intellij.psi.PsiAnnotation;
import com.intellij.psi.PsiClass;
import io.matrix.ide.plugin.domain.codescan.model.ScanContext;
import io.matrix.ide.plugin.psi.PsiAnnotationUtil;
import io.matrix.ide.plugin.psi.PsiMetaMapper;
import io.matrix.model.file.MdFile;

import java.util.List;

public abstract class MdFileScanMatcher<T extends MdFile> extends BaseScanMatcher {

    @Override
    public boolean match(ScanContext context) {
        return matchClass(context) && matchPackageOrAnnotation(context);
    }

    public abstract Class<T> getSupportClass();

    protected boolean matchClass(ScanContext context) {
        PsiClass psiClass = context.getClazz();
        if (psiClass == null) {
            return false;
        }
        if (psiClass.getQualifiedName() == null) {
            return false;
        }
        return true;
    }

    protected boolean matchPackageOrAnnotation(ScanContext context) {
        PsiClass psiClass = context.getClazz();
        if (psiClass == null) {
            return false;
        }
        String classFqn = psiClass.getQualifiedName();
        List<String> annoFqn = PsiAnnotationUtil.toAnnoFqn(this.getSupportClass());
        if (CollUtil.isEmpty(annoFqn)) {
            return false;
        } else if (context.hasContextScanModule()) {
            return false;
        } else {
            List<PsiAnnotation> psiAnnotations = PsiMetaMapper.getAnnotations(psiClass, annoFqn);
            return CollUtil.isNotEmpty(psiAnnotations);
        }
    }

    private boolean defaultPackageMatch(String classFqn) {
        return classFqn != null;
    }
}
