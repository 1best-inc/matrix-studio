package io.matrix.ide.plugin.domain.codescan.convert;

import com.intellij.psi.PsiAnnotation;
import io.matrix.annotation.Command;
import io.matrix.annotation.DomainEvent;
import io.matrix.annotation.Query;
import io.matrix.ide.plugin.domain.codescan.model.ScanContext;
import io.matrix.model.file.MdCompileUnit;
import org.jetbrains.annotations.NotNull;

public class CompileUnitScanConverter extends MdFileScanConverter<MdCompileUnit> {

    @Override
    protected Class<MdCompileUnit> getSupportClass() {
        return MdCompileUnit.class;
    }

    @Override
    protected void runWithSupportAnnotation(@NotNull ScanContext context, @NotNull MdCompileUnit meta, PsiAnnotation psiAnnotation) {
        super.runWithSupportAnnotation(context, meta, psiAnnotation);
        String qname = psiAnnotation.getQualifiedName();
        if (qname == null) {
            return;
        }
        if (qname.endsWith(Command.class.getSimpleName())) {
            meta.setAssetType("COMMAND");
        }
        if (qname.endsWith(Query.class.getSimpleName())) {
            meta.setAssetType("QUERY");
        }
        if (qname.endsWith(DomainEvent.class.getSimpleName())) {
            meta.setAssetType("DOMAIN_EVENT");
        }
    }
}
