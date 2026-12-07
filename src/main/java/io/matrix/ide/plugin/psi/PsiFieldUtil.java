package io.matrix.ide.plugin.psi;

import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiField;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/12
 * @description 描述
 */
public final class PsiFieldUtil {

    public static boolean hasFieldByName(@NotNull Collection<PsiField> classFields, @NotNull String fieldName) {
        return classFields.stream()
                .anyMatch(f -> fieldName.equals(f.getName()));
    }

    public static boolean hasFieldByName(@NotNull PsiClass psiClass, @NotNull String fieldName) {
        final Collection<PsiField> psiFields = PsiClassUtil.collectClassFieldsIntern(psiClass);
        return hasFieldByName(psiFields, fieldName);
    }

    public static PsiField findField(@NotNull PsiClass psiClass, @NotNull String fieldName) {
        final Collection<PsiField> psiFields = PsiClassUtil.collectClassFieldsIntern(psiClass);
        return findField(psiFields, fieldName);
    }

    public static PsiField findField(@NotNull Collection<PsiField> classFields, @NotNull String fieldName) {
        return classFields.stream()
                .filter(f -> fieldName.equals(f.getName()))
                .findFirst()
                .orElse(null);
    }
}
