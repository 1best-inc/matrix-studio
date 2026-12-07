package io.matrix.ide.plugin.domain.codescan.model;

import com.intellij.psi.PsiElement;
import com.intellij.psi.SmartPsiElementPointer;
import lombok.Data;

@Data
public class ScanError {
    private final String message;
    private SmartPsiElementPointer<PsiElement> refPsiElement;
    private final ScanErrorType type;

    public ScanError(String message, SmartPsiElementPointer<PsiElement> refPsiElement, ScanErrorType type) {
        this.message = message;
        this.refPsiElement = refPsiElement;
        this.type = type;
    }
}
