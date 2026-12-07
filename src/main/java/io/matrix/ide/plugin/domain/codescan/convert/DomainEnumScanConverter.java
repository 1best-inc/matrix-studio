package io.matrix.ide.plugin.domain.codescan.convert;

import com.intellij.psi.PsiAnnotation;
import com.intellij.psi.PsiClass;
import io.matrix.annotation.AssetType;
import io.matrix.ide.plugin.domain.codescan.model.ScanContext;
import io.matrix.ide.plugin.psi.PsiMetaMapper;
import io.matrix.model.code.EnumConstant;
import io.matrix.model.file.MdEnumObject;
import io.matrix.model.file.MdFile;
import org.jetbrains.annotations.NotNull;

import java.util.List;

// TODO: 读取枚举项目代码还未实现
public class DomainEnumScanConverter extends MdFileScanConverter<MdEnumObject> {

    @Override
    protected Class<MdEnumObject> getSupportClass() {
        return MdEnumObject.class;
    }

    @Override
    protected void runWithSupportAnnotation(@NotNull ScanContext context, @NotNull MdEnumObject meta, PsiAnnotation psiAnnotation) {
        super.runWithSupportAnnotation(context, meta, psiAnnotation);
        meta.setAssetType(AssetType.DOMAIN_OBJECT);
    }

    @Override
    protected boolean needScanMethods(ScanContext context, MdFile meta) {
        return false;
    }

    protected void convertFields(@NotNull ScanContext context, PsiClass psiClass, @NotNull MdEnumObject meta) {
        List<EnumConstant> constants = PsiMetaMapper.getEnumConstants(psiClass, false, false);
        if (constants != null && !constants.isEmpty()) {
            meta.getConstants().addAll(constants);
        }
    }
}
