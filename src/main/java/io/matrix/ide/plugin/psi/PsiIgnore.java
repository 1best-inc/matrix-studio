package io.matrix.ide.plugin.psi;

import com.intellij.psi.PsiField;
import com.intellij.psi.PsiMethod;
import com.intellij.psi.PsiModifierList;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

/**
 * PSI元素忽略判断工具类
 * 用于判断在处理PSI元素时是否应该忽略某些字段或方法
 */
public class PsiIgnore {

    /**
     * 判断是否应该忽略指定的字段
     *
     * @param psiField             PSI字段对象
     * @param ignoreStaticAndFinal 是否忽略static final修饰的字段
     * @return 如果字段应该被忽略则返回true
     */
    public static boolean isIgnore(@NotNull PsiField psiField, boolean ignoreStaticAndFinal) {
        PsiModifierList modifierList = psiField.getModifierList();
        
        Intrinsics.checkNotNullParameter(psiField, "psiField");
        if (modifierList == null) {
            return false;
        }
        Intrinsics.checkNotNullExpressionValue(psiField.getName(), "getName(...)");
        String name = psiField.getName();
        return (isSerialVersionUID(name, modifierList) ||
                isEnumConst(psiField) || (
                ignoreStaticAndFinal && isStaticFinal(modifierList)));
    }

    /**
     * 检查是否为 toString 方法
     */
    private static boolean isToString(@NotNull PsiMethod psiMethod) {
        if (!Intrinsics.areEqual(psiMethod.getName(), "toString")) {
            return false;
        }
        if (psiMethod.getParameterList().getParametersCount() != 0) {
            return false;
        }
        return isPublic(psiMethod.getModifierList());
    }

    // 修改 isIgnore 方法中的调用
    public static boolean isIgnore(@NotNull PsiMethod psiMethod) {
        Intrinsics.checkNotNullParameter(psiMethod, "psiMethod");
        return (!isPublic(psiMethod.getModifierList()) || 
                isHashCode(psiMethod.getName(), psiMethod.getModifierList()) || 
                isEquals(psiMethod.getName(), psiMethod.getModifierList()) || 
                isToString(psiMethod) ||
                isGetter(psiMethod) || 
                isSetter(psiMethod));
    }

    /**
     * 判断方法是否为 Getter 方法
     *
     * @param psiMethod PSI方法对象
     * @return 如果是 Getter 方法则返回 true
     */
    public static boolean isGetter(@NotNull PsiMethod psiMethod) {
        Intrinsics.checkNotNullParameter(psiMethod, "psiMethod");
        String name = psiMethod.getName();
        
        // 不能有参数
        if (psiMethod.getParameterList().getParametersCount() != 0) {
            return false;
        }
        
        // 必须有返回值
        if (psiMethod.getReturnType() == null) {
            return false;
        }
        
        // 必须是 public 方法
        if (!isPublic(psiMethod.getModifierList())) {
            return false;
        }

        // 检查 boolean 类型的 is 前缀方法
        if (name.startsWith("is") && name.length() > 2) {
            String returnType = psiMethod.getReturnType().getPresentableText();
            return "boolean".equals(returnType) || "Boolean".equals(returnType);
        }
        
        // 检查普通的 get 前缀方法
        return name.startsWith("get") && name.length() > 3;
    }

    /**
     * 判断方法是否为 Setter 方法
     *
     * @param psiMethod PSI方法对象
     * @return 如果是 Setter 方法则返回 true
     */
    public static boolean isSetter(@NotNull PsiMethod psiMethod) {
        Intrinsics.checkNotNullParameter(psiMethod, "psiMethod");
        String name = psiMethod.getName();
        
        // 方法名必须以 set 开头，且长度大于 3
        if (!name.startsWith("set") || name.length() <= 3) {
            return false;
        }
        
        // 必须只有一个参数
        if (psiMethod.getParameterList().getParametersCount() != 1) {
            return false;
        }
        
        // 返回值必须是 void
        if (!"void".equals(psiMethod.getReturnType().getPresentableText())) {
            return false;
        }
        
        // 必须是 public 方法
        return isPublic(psiMethod.getModifierList());
    }

    /**
     * 字段是否因为transient修饰符而应该被忽略
     *
     * @param psiField PSI字段对象
     * @return 如果字段被transient修饰则返回true
     */
    public static boolean shouldIgnoreForTransient(@NotNull PsiField psiField) {
        Intrinsics.checkNotNullParameter(psiField, "psiField");
        psiField.getModifierList();
        return (psiField.getModifierList() != null) ? ((isTransient(psiField.getModifierList()) == true)) : false;
    }

    /**
     * 检查修饰符列表中是否包含transient修饰符
     */
    private static boolean isTransient(PsiModifierList modifierList) {
        return modifierList.hasModifierProperty("transient");
    }

    /**
     * 检查是否为public的hashCode方法
     */
    private static boolean isHashCode(String name, PsiModifierList modifierList) {
        return (Intrinsics.areEqual(name, "hashCode") && isPublic(modifierList));
    }

    /**
     * 检查是否为public的equals方法
     */
    private static boolean isEquals(String name, PsiModifierList modifierList) {
        return (Intrinsics.areEqual(name, "equals") && isPublic(modifierList));
    }

    /**
     * 检查字段是否为枚举常量
     */
    private static boolean isEnumConst(PsiField psiField) {
        return psiField instanceof com.intellij.psi.PsiEnumConstant;
    }

    /**
     * 检查修饰符列表中是否包含public修饰符，或者是接口中的方法
     */
    private static boolean isPublic(PsiModifierList modifierList) {
        if (modifierList.hasModifierProperty("public")) {
            return true;
        }
        // 检查是否是接口中的方法
        PsiMethod method = (PsiMethod) modifierList.getParent();
        if (method != null && method.getContainingClass() != null) {
            return method.getContainingClass().isInterface();
        }
        return false;
    }

    /**
     * 检查是否为static final修饰的serialVersionUID字段
     */
    private static boolean isSerialVersionUID(String name, PsiModifierList modifierList) {
        return (Intrinsics.areEqual(name, "serialVersionUID") && isStaticFinal(modifierList));
    }

    /**
     * 检查修饰符列表中是否同时包含static和final修饰符
     */
    private static boolean isStaticFinal(PsiModifierList modifierList) {
        return modifierList.hasModifierProperty("static") && modifierList.hasModifierProperty("final");
    }
}
