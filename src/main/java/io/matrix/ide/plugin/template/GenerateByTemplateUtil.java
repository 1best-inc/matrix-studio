package io.matrix.ide.plugin.template;

import cn.hutool.core.collection.CollUtil;
import com.intellij.codeInsight.generation.GenerateMembersUtil;
import com.intellij.ide.highlighter.JavaFileType;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.psi.*;
import com.intellij.psi.codeStyle.CodeStyleManager;
import com.intellij.util.Function;
import com.intellij.util.IncorrectOperationException;
import io.matrix.ide.plugin.domain.project.MtProjectService;
import io.matrix.ide.plugin.psi.PsiClassHelper;
import io.matrix.model.Metadata;
import io.matrix.model.element.MdField;
import io.matrix.model.element.MdMethod;
import io.matrix.model.file.MdFile;
import org.jetbrains.java.generate.GenerationUtil;
import org.jetbrains.java.generate.exception.GenerateCodeException;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/12
 * @description 描述
 */
public final class GenerateByTemplateUtil {
    private static final Logger LOG = Logger.getInstance(GenerateMembersUtil.class);
    private static final String EMPTY = "";

//    public static PsiElement createElement(Project project, GenerateInfoBase info) {
//        FileTemplate template = info.getTemplate();
//        String fileName = info.getMetadata().getName();
//        try {
//            PsiElement element = FileTemplateUtil.createFromTemplate(template, fileName, info.getPropMap(), info.getDirectory(), null);
//            if(info.isReformat()) {
//                element = CodeStyleManager.getInstance(project).reformat(element);
//            }
//            return element;
//        } catch (Exception e) {
//            LOG.error(e);
//            throw new GenerateCodeException(e);
//        }
//    }

    public static String evaluate(GenerateInfoBase info) {
        Function<String, String> calculateTemplateText =
                currentTemplate -> GenerationUtil.velocityGenerateCode(null, Collections.emptyList(), Collections.emptyList(), new HashMap<>(), info.getPropMap(), currentTemplate, 0, false, false);
        try {
            return calculateTemplateText.fun(info.getTemplateText());
        } catch (GenerateCodeException e) {
            LOG.error(e);
            return null;
        }
    }

    // 用于velocity模版中的回调，propMap为原调用参数, current为当前正在转换的元数据
    public static String evaluate(String templateName, Map<String, Object> propMap, Metadata current) {
        if (CollUtil.isEmpty(propMap) || !propMap.containsKey("project")) {
            return EMPTY;
        }
        try {
            Project project = (Project)propMap.get("project");
            MtProjectService projectService = project.getService(MtProjectService.class);
            String templateText = projectService.getTemplateText(templateName);
            propMap.put("current", current);
            Function<String, String> calculateTemplateText =
                    currentTemplate -> GenerationUtil.velocityGenerateCode(null, Collections.emptyList(), Collections.emptyList(), new HashMap<>(), propMap, currentTemplate, 0, false, false);
            return calculateTemplateText.fun(templateText);
        } catch (Exception e) {
            LOG.error(e);
            return EMPTY;
        }
    }

    public static PsiElement createElement(Project project, GenerateInfoBase info) {
        PsiFileFactory fileFactory = PsiFileFactory.getInstance(project);
        Function<String, String> calculateTemplateText =
                currentTemplate -> GenerationUtil.velocityGenerateCode(null, Collections.emptyList(), Collections.emptyList(), new HashMap<>(), info.getPropMap(), currentTemplate, 0, false, false);
        String classText;
        try {
            classText = calculateTemplateText.fun(info.getTemplateText());
        } catch (GenerateCodeException e) {
            LOG.error(e);
            throw e;
        }
        PsiFile psiFile;
        try {
            String fileName = info.getMetadata().getName() + ".java";
            psiFile = fileFactory.createFileFromText(fileName, JavaFileType.INSTANCE, classText);
        } catch (IncorrectOperationException e) {
            LOG.error(e);
            throw new GenerateCodeException(e);
        }
        PsiClassHelper.addImports(project, (PsiJavaFile)psiFile, info.getImports());
        if (info.isReformat()) {
            psiFile = (PsiFile)CodeStyleManager.getInstance(project).reformat(psiFile);
        }
        PsiDirectory directory = info.getDirectory();
        directory.add(psiFile);
        return psiFile;
    }

    public static PsiClass createClass(Project project, GenerateInfoBase info) {
        PsiFileFactory fileFactory = PsiFileFactory.getInstance(project);
        Function<String, String> calculateTemplateText =
                currentTemplate -> GenerationUtil.velocityGenerateCode(null, Collections.emptyList(), Collections.emptyList(), new HashMap<>(), info.getPropMap(), currentTemplate, 0, false, false);
        String classText;
        try {
            classText = calculateTemplateText.fun(info.getTemplateText());
        } catch (GenerateCodeException e) {
            LOG.info(e);
            throw e;
        }
        PsiClass result;
        try {
            PsiDirectory directory = info.getDirectory();
            String fileName = info.getMetadata().getName() + ".java";
            PsiFile psiFile = fileFactory.createFileFromText(fileName, JavaFileType.INSTANCE, classText);
            result = PsiClassHelper.getClassFrom(psiFile);
            directory.add(psiFile);
        } catch (IncorrectOperationException e) {
            throw new GenerateCodeException(e);
        }
        if (info.isReformat()) {
            result = (PsiClass) CodeStyleManager.getInstance(project).reformat(result);
        }
        return result;
    }

    public static PsiMethod generateMethod(Project project, PsiClass psiClass, MdFile file, MdMethod method) {
        GenerateInfoBase info = GenerateInfoBase.getGenerateInfo(project, file, method, psiClass.isInterface());
        PsiElementFactory factory = JavaPsiFacade.getElementFactory(project);
        Function<String, String> calculateTemplateText =
                currentTemplate -> GenerationUtil.velocityGenerateCode(psiClass, Collections.emptyList(), Collections.emptyList(), new HashMap<>(), info.getPropMap(), currentTemplate, 0, false, false);
        String methodText;
        try {
            methodText = calculateTemplateText.fun(info.getTemplateText());
        } catch (GenerateCodeException e) {
            LOG.info(e);
            throw e;
        }
        PsiMethod result;
        try {
            result = factory.createMethodFromText(methodText, psiClass);
        } catch (IncorrectOperationException e) {
            throw new GenerateCodeException(e);
        }

        PsiClassHelper.addImports(project, psiClass, info.getImports());
        result = (PsiMethod) CodeStyleManager.getInstance(project).reformat(result);
        return result;
    }

    public static PsiField generateField(Project project, PsiClass psiClass, MdFile file, MdField field) {
        GenerateInfoBase info = GenerateInfoBase.getGenerateInfo(project, file, field);
        PsiElementFactory factory = JavaPsiFacade.getElementFactory(project);
        Function<String, String> calculateTemplateText =
                currentTemplate -> GenerationUtil.velocityGenerateCode(psiClass, Collections.emptyList(), Collections.emptyList(), new HashMap<>(), info.getPropMap(), currentTemplate, 0, false, false);
        String fieldText;
        try {
            fieldText = calculateTemplateText.fun(info.getTemplateText());
        } catch (GenerateCodeException e) {
            LOG.info(e);
            throw e;
        }
        PsiField result;
        try {
            result = factory.createFieldFromText(fieldText, psiClass);
        } catch (IncorrectOperationException e) {
            throw new GenerateCodeException(e);
        }

        PsiClassHelper.addImports(project, psiClass, info.getImports());
        result = (PsiField) CodeStyleManager.getInstance(project).reformat(result);
        return result;
    }
}
