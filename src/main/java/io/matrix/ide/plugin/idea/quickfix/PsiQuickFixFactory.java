package io.matrix.ide.plugin.idea.quickfix;

import com.intellij.codeInspection.LocalQuickFix;
import com.intellij.psi.PsiAnnotation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @description 描述
 */
public final class PsiQuickFixFactory {

    public static LocalQuickFix createChangeAnnotationParameterFix(@NotNull PsiAnnotation psiAnnotation,
                                                                   @NotNull String name,
                                                                   @Nullable String newValue) {
       return null;
    }
}
