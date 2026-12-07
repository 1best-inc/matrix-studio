package io.matrix.ide.plugin.psi;

import com.intellij.openapi.project.Project;
import com.intellij.psi.*;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.psi.util.MethodSignature;
import com.intellij.psi.util.MethodSignatureUtil;
import io.matrix.model.element.MdInput;
import io.matrix.model.element.MdMethod;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * @author Plushnikov Michail
 */
public final class PsiMethodUtil {

    public static boolean hasMethodByName(@NotNull Collection<PsiMethod> classMethods, @NotNull String methodName, int paramCount) {
        return classMethods.stream()
                .filter(m -> methodName.equals(m.getName()))
                .anyMatch(m -> acceptedParameterCount(m, paramCount));
    }

    public static boolean hasSimilarMethod(@NotNull Collection<PsiMethod> classMethods, @NotNull String methodName, int paramCount) {
        return classMethods.stream()
                .filter(m -> methodName.equalsIgnoreCase(m.getName()))
                .anyMatch(m -> acceptedParameterCount(m, paramCount));
    }

    private static boolean acceptedParameterCount(@NotNull PsiMethod classMethod, int methodArgCount) {
        int minArgs = classMethod.getParameterList().getParametersCount();
        int maxArgs = minArgs;
        if (classMethod.isVarArgs()) {
            minArgs--;
            maxArgs = Integer.MAX_VALUE;
        }
        return !(methodArgCount < minArgs || methodArgCount > maxArgs);
    }

    public static MethodSignature getMethodSignature(Project project, @NotNull MdMethod method) {
        // TODO: Implement this method
        String methodName = method.getName();
        JavaPsiFacade facade = JavaPsiFacade.getInstance(project);

        PsiType[] typeArray = new PsiType[0];
        if (method.getInputs() != null) {
            typeArray = method.getInputs().stream()
                    .map(input -> facade.getElementFactory().createType(facade.findClass(input.getTypeCanonicalText(), GlobalSearchScope.allScope(project))))
                    .toArray(PsiType[]::new);

        }
        return MethodSignatureUtil.createMethodSignature(methodName, typeArray, PsiTypeParameter.EMPTY_ARRAY, PsiSubstitutor.EMPTY);
    }

    public static PsiMethod findMethod(@NotNull PsiClass psiClass, @NotNull MdMethod method) {
        MethodSignature methodSignature = getMethodSignature(psiClass.getProject(), method);
        return MethodSignatureUtil.findMethodBySignature(psiClass, methodSignature, false);
    }

    public static PsiMethod findMethod2(@NotNull PsiClass psiClass, @NotNull MdMethod method) {
        String methodName = method.getName();
        int paramCount = method.getInputs() != null ? method.getInputs().size() : 0;
        
        // 获取类中所有public方法
        PsiMethod[] allMethods = psiClass.getMethods();
        for (PsiMethod psiMethod : allMethods) {
            // 只考虑public方法
            if (!psiMethod.hasModifierProperty(PsiModifier.PUBLIC)) {
                continue;
            }
            
            // 检查方法名是否匹配
            if (!methodName.equals(psiMethod.getName())) {
                continue;
            }
            
            // 检查参数数量是否匹配
            PsiParameterList parameterList = psiMethod.getParameterList();
            if (parameterList.getParametersCount() != paramCount) {
                continue;
            }
            
            // 如果没有参数，直接返回匹配的方法
            if (paramCount == 0) {
                return psiMethod;
            }
            
            // 检查参数类型是否匹配
            boolean parametersMatch = true;
            PsiParameter[] parameters = parameterList.getParameters();
            for (int i = 0; i < paramCount; i++) {
                MdInput mdInput = method.getInputs().get(i);
                String mdParamType = mdInput.getTypeCanonicalText();
                String psiParamType = parameters[i].getType().getCanonicalText();
                
                // 简单的类型名称比较，可以根据需要进行更复杂的类型兼容性检查
                if (!mdParamType.equals(psiParamType) && 
                    !psiParamType.endsWith("." + mdParamType)) {
                    parametersMatch = false;
                    break;
                }
            }
            
            if (parametersMatch) {
                return psiMethod;
            }
        }
        
        return null;
    }
}
