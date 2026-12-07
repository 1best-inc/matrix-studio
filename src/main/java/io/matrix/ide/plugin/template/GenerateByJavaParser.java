package io.matrix.ide.plugin.template;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.intellij.codeInsight.generation.GenerateMembersUtil;
import com.intellij.ide.highlighter.JavaFileType;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiFileFactory;
import com.intellij.psi.codeStyle.CodeStyleManager;
import com.intellij.util.Function;
import com.intellij.util.IncorrectOperationException;
import io.matrix.ide.plugin.domain.project.MtProjectService;
import io.matrix.model.MdKind;
import io.matrix.model.Metadata;
import io.matrix.model.element.MdAnnotation;
import io.matrix.model.element.MdField;
import io.matrix.model.element.MdInput;
import io.matrix.model.element.MdMethod;
import io.matrix.model.file.MdFile;
import org.jetbrains.java.generate.GenerationUtil;
import org.jetbrains.java.generate.exception.GenerateCodeException;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class GenerateByJavaParser {
    private static final Logger LOG = Logger.getInstance(GenerateMembersUtil.class);
    private static final String EMPTY = "";

    public static CompilationUnit createClass(Project project, GenerateInfoBase info) {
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
        CompilationUnit cu = StaticJavaParser.parse(classText);
        if (CollUtil.isNotEmpty(info.getImports())) {
            for (Object importNs : info.getImports()) {
                cu.addImport((String) importNs);
            }
        }
        classText = cu.toString();
        PsiFile psiFile;
        try {
            String fileName = info.getMetadata().getName() + ".java";
            psiFile = fileFactory.createFileFromText(fileName, JavaFileType.INSTANCE, classText);
        } catch (IncorrectOperationException e) {
            LOG.error(e);
            throw new GenerateCodeException(e);
        }
        if (info.isReformat()) {
            psiFile = (PsiFile) CodeStyleManager.getInstance(project).reformat(psiFile);
        }
        PsiDirectory directory = info.getDirectory();
        directory.add(psiFile);
        return cu;
    }

    public static boolean isInterface(MdFile file) {
        MdKind mdKind = file.getKind();
        switch (mdKind) {
            case EXTENSION_POINT:
            case MODEL_MAPPING:
            case BIZ_CAPACITY_API:
                return true;
            default:
                return "CONVERTOR" == file.getAssetType();
        }
    }

    public static MethodDeclaration generateMethod(MdFile file, MdMethod method, Map<String, Object> propMap) {
        try {
            // 创建方法声明
            MethodDeclaration methodDeclaration = new MethodDeclaration();
            methodDeclaration.setName(method.getName());

            // 添加方法注解
            if (method.getAnnotations() != null) {
                for (MdAnnotation annotation : method.getAnnotations()) {
                    AnnotationExpr annotationExpr = StaticJavaParser.parseAnnotation(annotation.toJavaString());
                    methodDeclaration.addAnnotation(annotationExpr);
                }
            }

            // 设置返回类型
            String returnType = method.getReturnType();
            if (returnType != null && !returnType.isEmpty() && !"void".equals(returnType)) {
                methodDeclaration.setType(returnType);
            } else {
                methodDeclaration.setType("void");
            }

            // 添加参数
            if (method.getInputs() != null) {
                for (MdInput input : method.getInputs()) {
                    String paramType = input.getTypePresentableText();
                    String paramName = input.getName();
                    methodDeclaration.addParameter(paramType, paramName);
                }
            }

            // 接口方法不生成方法体
            if (isInterface(file)) {
                methodDeclaration.setBody(null);
                return methodDeclaration;
            }
            // 设置修饰符为public
            methodDeclaration.setPublic(true);
            // 生成方法体
            String methodBody = null;
            String template = method.getFirstProperty("template");
            if (StrUtil.isNotBlank(template)) {
                methodBody = GenerateByTemplateUtil.evaluate(template, propMap, method);
            } else {
                methodBody = generateMethodBodyForMethod(method, file, propMap);
            }
            if (StrUtil.isNotBlank(methodBody)) {
                try {
                    // 解析方法体
                    BlockStmt blockStmt = StaticJavaParser.parseBlock("{ " + methodBody + " }");
                    methodDeclaration.setBody(blockStmt);
                } catch (Exception e) {
                    // 如果解析失败，使用默认的方法体
                    BlockStmt defaultBody = new BlockStmt();
                    if ("void".equals(returnType)) {
                        // do nothing
                    } else {
                        defaultBody.addStatement("return null;");
                    }
                    methodDeclaration.setBody(defaultBody);
                }
            } else {
                // 默认方法体
                BlockStmt defaultBody = new BlockStmt();
                if ("void".equals(returnType)) {

                } else {
                    defaultBody.addStatement("return null;");
                }
                methodDeclaration.setBody(defaultBody);
            }
            return methodDeclaration;

        } catch (Exception e) {
            LOG.error("Failed to generate method: " + e.getMessage(), e);
            // 返回一个基本的方法声明
            MethodDeclaration fallbackMethod = new MethodDeclaration();
            fallbackMethod.setName(method.getName());
            fallbackMethod.setType("void");
            fallbackMethod.setPublic(true);
            BlockStmt body = new BlockStmt();
            body.addStatement("// Error generating method");
            fallbackMethod.setBody(body);
            return fallbackMethod;
        }
    }

    public static FieldDeclaration generateField(MdFile file, MdField field) {
        try {

        } catch (Exception e) {
            LOG.error("Failed to generate field: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * 为方法生成方法体内容
     */
    private static String generateMethodBodyForMethod(MdMethod method, MdFile file, Map<String, Object> propMap) {
        try {
            String template = method.getFirstProperty("template");
            if (StrUtil.isNotBlank(template)) {
                return GenerateByTemplateUtil.evaluate(template, propMap, file);
            }
            // 默认方法体
            String returnType = method.getReturnType();
            if (returnType == null || returnType.isEmpty() || "void".equals(returnType)) {
                return "// TODO: Implement method";
            } else {
                return "// TODO: Implement method\nreturn null;";
            }
        } catch (Exception e) {
            // 如果生成失败，返回默认实现
            String returnType = method.getReturnType();
            if (returnType == null || returnType.isEmpty() || "void".equals(returnType)) {
                return "// TODO: Implement method";
            } else {
                return "// TODO: Implement method\nreturn null;";
            }
        }
    }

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

    public static String evaluate(String templateName, Map<String, Object> propMap, Metadata current) {
        if (CollUtil.isEmpty(propMap) || !propMap.containsKey("project")) {
            return EMPTY;
        }
        try {
            Project project = (Project) propMap.get("project");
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
}
