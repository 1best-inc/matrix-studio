package io.matrix.ide.plugin.domain.codescan.convert;

import cn.hutool.core.util.StrUtil;
import com.intellij.psi.PsiAnnotation;
import io.matrix.annotation.AssetType;
import io.matrix.annotation.DomainObjectType;
import io.matrix.ide.plugin.MatrixClassNames;
import io.matrix.ide.plugin.domain.codescan.model.ScanContext;
import io.matrix.ide.plugin.psi.PsiAnnotationUtil;
import io.matrix.model.file.MdDomainObject;
import org.jetbrains.annotations.NotNull;

public class DomainObjectScanConverter extends MdFileScanConverter<MdDomainObject> {

    @Override
    protected Class<MdDomainObject> getSupportClass() {
        return MdDomainObject.class;
    }

    @Override
    protected void runWithSupportAnnotation(@NotNull ScanContext context, @NotNull MdDomainObject meta, PsiAnnotation psiAnnotation) {
        super.runWithSupportAnnotation(context, meta, psiAnnotation);
        meta.setAssetType(AssetType.DOMAIN_OBJECT);
        if (StrUtil.equals(psiAnnotation.getQualifiedName(), MatrixClassNames.DOMAIN_OBJECT)) {
            String value = PsiAnnotationUtil.getEnumAnnotationValue(psiAnnotation, "type", "VALUE_OBJECT");
            meta.setObjectType(DomainObjectType.of(value));
        }
    }
}
