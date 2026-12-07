package io.matrix.ide.plugin.psi;

import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleUtilCore;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Comparing;
import com.intellij.psi.*;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.psi.util.PsiUtil;
import io.matrix.model.StringExt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PsiTypeUtil {

    @NotNull
    public static PsiType extractOneElementType(@NotNull PsiType psiType, @NotNull PsiManager psiManager) {
        return extractOneElementType(psiType, psiManager, CommonClassNames.JAVA_LANG_ITERABLE, 0);
    }

    @NotNull
    public static PsiType extractOneElementType(@NotNull PsiType psiType, @NotNull PsiManager psiManager, final String superClass, final int paramIndex) {
        PsiType oneElementType = substituteTypeParameter(psiType, superClass, paramIndex);
        if (null == oneElementType) {
            oneElementType = getJavaLangObject(psiManager);
        }
        return oneElementType;
    }

    private static PsiType substituteTypeParameter(@NotNull PsiType psiType, String superClass, int paramIndex) {
        PsiType oneElementType = PsiUtil.substituteTypeParameter(psiType, superClass, paramIndex, true);
        if (oneElementType instanceof PsiWildcardType) {
            oneElementType = ((PsiWildcardType) oneElementType).getBound();
        }
        return oneElementType;
    }

    @NotNull
    public static PsiType extractAllElementType(@NotNull PsiType psiType, @NotNull PsiManager psiManager) {
        return extractAllElementType(psiType, psiManager, CommonClassNames.JAVA_LANG_ITERABLE, 0);
    }

    @NotNull
    public static PsiType extractAllElementType(@NotNull PsiType psiType, @NotNull PsiManager psiManager, final String superClass, final int paramIndex) {
        PsiType oneElementType = substituteTypeParameter(psiType, superClass, paramIndex);

        if (null == oneElementType || Comparing.equal(getJavaLangObject(psiManager), oneElementType)) {
            return PsiWildcardType.createUnbounded(psiManager);
        } else {
            return PsiWildcardType.createExtends(psiManager, oneElementType);
        }
    }

    @NotNull
    private static PsiClassType getJavaLangObject(@NotNull PsiManager psiManager) {
        return PsiType.getJavaLangObject(psiManager, GlobalSearchScope.allScope(psiManager.getProject()));
    }

    @NotNull
    public static PsiType createCollectionType(@NotNull PsiManager psiManager, final String collectionQualifiedName, PsiType @NotNull ... psiTypes) {
        final Project project = psiManager.getProject();
        final GlobalSearchScope globalsearchscope = GlobalSearchScope.allScope(project);
        final JavaPsiFacade facade = JavaPsiFacade.getInstance(project);

        final PsiClass genericClass = facade.findClass(collectionQualifiedName, globalsearchscope);
        if (null != genericClass) {
            return JavaPsiFacade.getElementFactory(project).createType(genericClass, psiTypes);
        } else {
            return getJavaLangObject(psiManager);
        }
    }

    @Nullable
    public static String getQualifiedName(@NotNull PsiType psiType) {
        final PsiClass psiFieldClass = PsiUtil.resolveClassInType(psiType);
        Module module = ModuleUtilCore.findModuleForPsiElement(psiFieldClass);
        return psiFieldClass != null ? String.format("%s:%s", module.getName(), psiFieldClass.getQualifiedName()) : null;
    }

    public static String qualifiedNameWithParams(PsiType psiType) {
        return psiType.getCanonicalText();
    }

    public static String qualifiedName(PsiType psiType) {
        String canonicalText = psiType.getCanonicalText();
        return removeParameterType(canonicalText);
    }

    public static String removeParameterType(String canonicalText) {
        return StringExt.substringBeforeFirst(canonicalText, "<", canonicalText);
    }

    public static String defaultName(PsiElement element) {
        if (element instanceof PsiNamedElement namedElement) {
            return namedElement.getName();
        }
        return "anonymous";
    }

    public static String getPackage(@NotNull PsiClass psiClass) {
        PsiFile containingFile = psiClass.getContainingFile();
        if (containingFile instanceof PsiJavaFile) {
            return ((PsiJavaFile) containingFile).getPackageName();
        }
        return "";
    }

}
