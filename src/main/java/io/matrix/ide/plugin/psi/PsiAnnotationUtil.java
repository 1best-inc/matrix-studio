package io.matrix.ide.plugin.psi;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableListMultimap;
import com.intellij.codeInsight.AnnotationUtil;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.psi.*;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.util.containers.ContainerUtil;
import io.matrix.annotation.*;
import io.matrix.model.file.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Some util methods for annotation processing
 *
 * @author peichhorn
 * @author Plushnikov Michail
 */
public final class PsiAnnotationUtil {

    private static final ImmutableListMultimap<Class, String> metaAnnoMap;
    private static final ImmutableListMultimap<String, Class> annoMetaMap;

    static {
        metaAnnoMap = ImmutableListMultimap.<Class, String>builder()
                .put(MdApplicationService.class, ApplicationService.class.getName())
                .put(MdDomainService.class, DomainService.class.getName())
                .put(MdDomainObject.class, DomainObject.class.getName())
                .put(MdDataModel.class, "com.baomidou.mybatisplus.annotation.TableName")
                .put(MdDataModel.class, "javax.persistence.Table")
                .put(MdBizCapacityService.class, BizCapacityService.class.getName())
                .put(MdBizCapacityService.class, "com.alibaba.dubbo.config.annotation.Service")
                .put(MdBizCapacityService.class, "com.zto.zsmp.annotation.ZsmpService")
                .put(MdBizCapacityService.class, "org.springframework.stereotype.Controller")
                .put(MdBizCapacityService.class, "org.springframework.web.bind.annotation.RestController")
                .put(MdDomainEvent.class, DomainEvent.class.getName())
                .put(MdDomainEventConsumer.class, DomainEventConsumer.class.getName())
                .put(MdCompileUnit.class, Command.class.getName())
                .put(MdCompileUnit.class, Query.class.getName())
                .put(MdCompileUnit.class, CompileUnit.class.getName())
                .put(MdEnumObject.class, DomainObject.class.getName())
                .build();
        annoMetaMap = metaAnnoMap.inverse();
    }

    @NotNull
    public static PsiAnnotation createAnnotation(@NotNull PsiModifierListOwner psiModifierListOwner, String annotationClassName) {
        return createAnnotation(psiModifierListOwner, "", annotationClassName);
    }

    @NotNull
    public static PsiAnnotation createAnnotation(@NotNull PsiModifierListOwner psiModifierListOwner,
                                                 @Nullable String value,
                                                 String annotationClassName) {
        final PsiElementFactory elementFactory = JavaPsiFacade.getElementFactory(psiModifierListOwner.getProject());
        final PsiClass psiClass = PsiTreeUtil.getParentOfType(psiModifierListOwner, PsiClass.class);
        final String valueString = StringUtil.isNotEmpty(value) ? "(" + value + ")" : "";
        PsiAnnotation annotation = elementFactory.createAnnotationFromText("@" + annotationClassName + valueString, psiClass);

        psiModifierListOwner.getModifierList().addAfter(annotation, null);
        return annotation;
    }

    @NotNull
    public static <T> Collection<T> getAnnotationValues(@NotNull PsiAnnotation psiAnnotation, @NotNull String parameter, @NotNull Class<T> asClass) {
        Collection<T> result = Collections.emptyList();
        PsiAnnotationMemberValue attributeValue = psiAnnotation.findAttributeValue(parameter);
        if (attributeValue instanceof PsiArrayInitializerMemberValue arrayValue) {
            final PsiAnnotationMemberValue[] memberValues = arrayValue.getInitializers();
            result = new ArrayList<>(memberValues.length);

            for (PsiAnnotationMemberValue memberValue : memberValues) {
                T value = resolveElementValue(memberValue, asClass);
                if (null != value) {
                    result.add(value);
                }
            }
        } else if (null != attributeValue) {
            T value = resolveElementValue(attributeValue, asClass);
            if (null != value) {
                result = Collections.singletonList(value);
            }
        }
        return result;
    }

    public static boolean hasDeclaredProperty(@NotNull PsiAnnotation psiAnnotation, @NotNull String parameter) {
        return null != psiAnnotation.findDeclaredAttributeValue(parameter);
    }

    public static boolean getBooleanAnnotationValue(@NotNull PsiAnnotation psiAnnotation, @NotNull String parameter, boolean defaultValue) {
        final Boolean result = psiAnnotation.hasAttribute(parameter) ? AnnotationUtil.getBooleanAttributeValue(psiAnnotation, parameter) : null;
        return result == null ? defaultValue : result;
    }

    public static String getStringAnnotationValue(@NotNull PsiAnnotation psiAnnotation, @NotNull String parameter, String defaultValue) {
        final String result = AnnotationUtil.getDeclaredStringAttributeValue(psiAnnotation, parameter);
        return result != null ? result : defaultValue;
    }

    public static String getEnumAnnotationValue(@NotNull PsiAnnotation psiAnnotation, @NotNull String attributeName, String defaultValue) {
        PsiAnnotationMemberValue attrValue = psiAnnotation.findDeclaredAttributeValue(attributeName);
        String result = attrValue != null ? resolveElementValue(attrValue, String.class) : null;
        return result != null ? result : defaultValue;
    }

    public static Integer getIntAnnotationValue(@NotNull PsiAnnotation psiAnnotation, @NotNull String attributeName, Integer defaultValue) {
        PsiAnnotationMemberValue attrValue = psiAnnotation.findDeclaredAttributeValue(attributeName);
        PsiConstantEvaluationHelper evaluationHelper = JavaPsiFacade.getInstance(psiAnnotation.getProject()).getConstantEvaluationHelper();
        Object result = evaluationHelper.computeConstantExpression(attrValue);
        return result instanceof Number number ? number.intValue() : defaultValue;
    }

    @Nullable
    private static <T> T resolveElementValue(@NotNull PsiElement psiElement, @NotNull Class<T> asClass) {
        T value = null;
        if (psiElement instanceof PsiReferenceExpression psiExpression) {
            final PsiElement resolved = psiExpression.resolve();

            if (resolved instanceof PsiEnumConstant psiEnumConstant) {
                //Enums are supported as VALUE-Strings only
                if (asClass.isAssignableFrom(String.class)) {
                    value = (T) psiEnumConstant.getName();
                }
            } else if (resolved instanceof PsiVariable psiVariable) {
                Object elementValue = psiVariable.computeConstantValue();
                if (null != elementValue && asClass.isAssignableFrom(elementValue.getClass())) {
                    value = (T) elementValue;
                }
            }
        } else if (psiElement instanceof PsiLiteralExpression) {
            Object elementValue = ((PsiLiteralExpression) psiElement).getValue();
            if (null != elementValue && asClass.isAssignableFrom(elementValue.getClass())) {
                value = (T) elementValue;
            }
        } else if (psiElement instanceof PsiClassObjectAccessExpression) {
            PsiTypeElement elementValue = ((PsiClassObjectAccessExpression) psiElement).getOperand();
            //Enums are supported as VALUE-Strings only
            if (asClass.isAssignableFrom(PsiType.class)) {
                value = (T) elementValue.getType();
            }
        } else if (psiElement instanceof PsiAnnotation) {
            if (asClass.isAssignableFrom(PsiAnnotation.class)) {
                value = (T) psiElement;
            }
        } else if (psiElement instanceof PsiPrefixExpression) {
            if (asClass.isAssignableFrom(String.class)) {
                String expressionText = psiElement.getText();
                value = (T) expressionText;
            }
        }
        return value;
    }

    @Nullable
    public static Boolean getDeclaredBooleanAnnotationValue(@NotNull PsiAnnotation psiAnnotation, @NotNull String parameter) {
        PsiAnnotationMemberValue attributeValue = psiAnnotation.findDeclaredAttributeValue(parameter);
        final JavaPsiFacade javaPsiFacade = JavaPsiFacade.getInstance(psiAnnotation.getProject());
        Object constValue = javaPsiFacade.getConstantEvaluationHelper().computeConstantExpression(attributeValue);
        return constValue instanceof Boolean ? (Boolean) constValue : null;
    }

    public static void deleteAnnotation(@NotNull PsiModifierListOwner psiModifierListOwner, @NotNull String... annotationFQNs) {
        for (String annotationFQN : annotationFQNs) {
            PsiAnnotation annotation = findAnnotation(psiModifierListOwner, annotationFQN);
            if (null != annotation) {
                annotation.delete();
            }
        }
    }

    @Nullable
    public static PsiAnnotation findAnnotation(@NotNull PsiModifierListOwner psiModifierListOwner, @NotNull String annotationFQN) {
      return psiModifierListOwner.getAnnotation(annotationFQN);
    }


    @Nullable
    public static PsiAnnotation findAnnotation(@NotNull PsiModifierListOwner psiModifierListOwner, String @NotNull ... annotationFQNs) {
      for (String annotationFQN : annotationFQNs) {
        PsiAnnotation annotation = psiModifierListOwner.getAnnotation(annotationFQN);
        if (annotation != null) {
          return annotation;
        }
      }
      return null;
    }

    public static boolean isAnnotatedWith(@NotNull PsiModifierListOwner psiModifierListOwner, @NotNull String annotationFQN) {
      return psiModifierListOwner.hasAnnotation(annotationFQN);
    }

    public static boolean isNotAnnotatedWith(@NotNull PsiModifierListOwner psiModifierListOwner, String annotationTypeName) {
      return !isAnnotatedWith(psiModifierListOwner, annotationTypeName);
    }

    public static boolean isAnnotatedWith(@NotNull PsiModifierListOwner psiModifierListOwner, String @NotNull ... annotationTypes) {
      return null != findAnnotation(psiModifierListOwner, annotationTypes);
    }

    public static boolean isNotAnnotatedWith(@NotNull PsiModifierListOwner psiModifierListOwner, String @NotNull ... annotationTypes) {
      return !isAnnotatedWith(psiModifierListOwner, annotationTypes);
    }

    @NotNull
    public static String getShortNameOf(@NotNull PsiAnnotation psiAnnotation) {
      PsiJavaCodeReferenceElement referenceElement = psiAnnotation.getNameReferenceElement();
      return StringUtil.notNullize(null == referenceElement ? null : referenceElement.getReferenceName());
    }

    public static boolean checkAnnotationsSimpleNameExistsIn(@NotNull PsiModifierListOwner modifierListOwner,
                                                             @NotNull Collection<String> annotationNames) {
      for (PsiAnnotation psiAnnotation : modifierListOwner.getAnnotations()) {
        final String shortName = getShortNameOf(psiAnnotation);
        if (annotationNames.contains(shortName)) {
          return true;
        }
      }
      return false;
    }

    @Nullable
    public static PsiAnnotation findAnnotationByShortNameOnly(@NotNull PsiModifierListOwner psiModifierListOwner,
                                                              String @NotNull ... annotationFQNs) {
      if (annotationFQNs.length > 0) {
        Collection<String> possibleShortNames = ContainerUtil.map(annotationFQNs, StringUtil::getShortName);

        for (PsiAnnotation psiAnnotation : psiModifierListOwner.getAnnotations()) {
          String shortNameOfAnnotation = getShortNameOf(psiAnnotation);
          if(possibleShortNames.contains(shortNameOfAnnotation)) {
            return psiAnnotation;
          }
        }
      }
      return null;
    }

    public static boolean checkAnnotationHasOneOfFQNs(@NotNull PsiAnnotation psiAnnotation,
                                                      String @NotNull ... annotationFQNs) {
      return ContainerUtil.or(annotationFQNs, psiAnnotation::hasQualifiedName);
    }

    public static Class<?> firstMetaClass(@Nullable String annoFqn) {
        ImmutableList<Class> classes = annoMetaMap.get(annoFqn);
        return classes.isEmpty() ? null : classes.get(0);
    }

    public static String firstMetaClassFqn(@Nullable String annoFqn) {
        ImmutableList<Class> classes = annoMetaMap.get(annoFqn);
        return classes.isEmpty() ? null : classes.get(0).getCanonicalName();
    }

    public static List<String> toAnnoFqn(Class metaClass) {
        return metaAnnoMap.get(metaClass);
    }

    public static List<Class> toMetaClasses(@Nullable String annoFqn) {
        return annoMetaMap.get(annoFqn);
    }
}
