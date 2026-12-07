package io.matrix.ide.plugin.domain.codegen.engine;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.project.Project;
import com.intellij.psi.*;
import com.intellij.psi.codeStyle.CodeStyleManager;
import io.matrix.ide.plugin.domain.codegen.CodeTemplateService;
import io.matrix.ide.plugin.psi.PsiClassHelper;
import io.matrix.ide.plugin.template.GenerateByJavaParser;
import io.matrix.ide.plugin.template.GenerateInfoBase;
import io.matrix.model.MdBlueprint;
import io.matrix.model.element.MdAnnotation;
import io.matrix.model.element.MdField;
import io.matrix.model.element.MdMethod;
import io.matrix.model.file.MdFile;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class JavaParserEngine implements GenerationEngine {
    private static final Logger LOG = Logger.getInstance(JavaParserEngine.class);

    @Override
    public boolean exists(GenerationContext ctx) {
        return null != PsiClassHelper.findClassBy(ctx.getProject(), ctx.getMdFile());
    }

    @Override
    public PsiElement generateAsset(GenerationContext ctx) {
        Project project = ctx.getProject();
        MdFile mdFile = ctx.getMdFile();
        MdBlueprint blueprint = ctx.getBlueprint();
        
        if (mdFile == null) {
            return null;
        }

        try {
            CodeTemplateService templateService = project.getService(CodeTemplateService.class);
            GenerateInfoBase<MdFile> generateInfo = templateService.getGenerateInfo(project, mdFile);
            if (generateInfo == null) {
                return null;
            }
            generateInfo.setBlueprint(blueprint);
            PsiDirectory dir = generateInfo.getDirectory();
            if (dir == null || dir.findFile(mdFile.getName() + ".java") != null) {
                return null;
            }
            // 使用JavaParser创建新类
            return createElementWithJavaParser(project, generateInfo);
        } catch (Exception e) {
            LOG.error("Error generating class with JavaParser", e);
            return null;
        }
    }

    @Override
    public PsiElement syncAsset(GenerationContext ctx) {
        Project project = ctx.getProject();
        MdFile mdFile = ctx.getMdFile();
        PsiFile psiFile = ctx.getPsiFile();
        
        if (mdFile == null || psiFile == null) {
            return psiFile;
        }

        // 从PsiFile中找到PsiClass
        PsiClass psiClass = null;
        if (psiFile instanceof PsiJavaFile javaFile) {
            PsiClass[] classes = javaFile.getClasses();
            if (classes.length > 0) {
                psiClass = classes[0];
            }
        }

        if (psiClass == null) {
            return psiFile;
        }

        try {
            CodeTemplateService templateService = project.getService(CodeTemplateService.class);
            GenerateInfoBase<MdFile> info = templateService.getGenerateInfo(project, mdFile);
            rebuildMemberWithJavaParser(psiClass, mdFile, info.getPropMap());
            return psiClass;
        } catch (Exception e) {
            LOG.error("Error syncing class with JavaParser", e);
            return psiFile;
        }
    }

    @Override
    public void formatAsset(PsiElement element) {
        if (element == null) {
            return;
        }

        try {
            Project project = element.getProject();
            CodeStyleManager styleManager = CodeStyleManager.getInstance(project);
            
            if (element instanceof PsiFile psiFile) {
                styleManager.reformatText(psiFile, 0, psiFile.getTextLength());
            } else if (element instanceof PsiClass psiClass) {
                PsiFile containingFile = psiClass.getContainingFile();
                if (containingFile != null) {
                    styleManager.reformatText(containingFile, 0, containingFile.getTextLength());
                }
            }
        } catch (Exception e) {
            LOG.error("Error formatting asset", e);
        }
    }

    private PsiElement createElementWithJavaParser(Project project, GenerateInfoBase<MdFile> info) {
        MdFile mdFile = info.getMetadata();
        String className = mdFile.getName();

        // 创建编译单元
        CompilationUnit cu = GenerateByJavaParser.createClass(project, info);
        // 添加导入
        for (String importName : info.getImports()) {
            cu.addImport(importName);
        }
        // 查找目录
        PsiDirectory directory = info.getDirectory();
        return directory.findFile(className + ".java");
    }

    private void rebuildMemberWithJavaParser(PsiClass psiClass, MdFile file, Map<String, Object> propMap) {
        if (file == null) {
            return;
        }

        try {
            // 1. 从 psiClass 的内容初始化CompilationUnit
            String classContent = psiClass.getContainingFile().getText();
            CompilationUnit cu = StaticJavaParser.parse(classContent);

            // 2. 处理字段
            if (file.getFields() != null) {
                for (MdField field : file.getFields()) {
                    processFieldWithJavaParser(cu, psiClass, file, field);
                }
            }

            // 3. 处理方法
            if (file.getMethods() != null) {
                for (MdMethod method : file.getMethods()) {
                    processMethodWithJavaParser(cu, psiClass, file, method, propMap);
                }
            }

            // 4. 应用修改到PSI
            String newContent = cu.toString();
            PsiFile containingFile = psiClass.getContainingFile();
            Document document = PsiDocumentManager.getInstance(psiClass.getProject()).getDocument(containingFile);

            if (document != null) {
                // 替换整个文档内容
                document.setText(newContent);
                // 提交文档更改到PSI
                PsiDocumentManager.getInstance(psiClass.getProject()).commitDocument(document);
            }
        } catch (Exception e) {
            LOG.error("Error rebuilding class members", e);
        }
    }

    private void processFieldWithJavaParser(CompilationUnit cu, PsiClass psiClass, MdFile mdFile, MdField mdField) {
        // 查找现有字段
        PsiField existingField = psiClass.findFieldByName(mdField.getName(), false);

        if (existingField == null) {
            // 字段不存在，创建新字段
            createNewFieldWithJavaParser(cu, mdFile, mdField);
        } else {
            // 字段存在，添加缺失的注解
            addFieldAnnotationsIfMissing(cu, existingField, mdField);
        }
    }

    private void processMethodWithJavaParser(CompilationUnit cu, PsiClass psiClass, MdFile mdFile, MdMethod mdMethod, Map<String, Object> propMap) {
        // 查找现有方法
        PsiMethod existingMethod = findMethodBySignature(psiClass, mdMethod);

        if (existingMethod == null) {
            // 方法不存在，使用 GenerateByJavaParser 创建方法
            MethodDeclaration methodDeclaration = GenerateByJavaParser.generateMethod(mdFile, mdMethod, propMap);
            ClassOrInterfaceDeclaration typeDeclaration = findTypeByName(cu, mdFile.getName());
            if (typeDeclaration != null) {
                typeDeclaration.addMember(methodDeclaration);
            }
        } else {
            // 方法存在，添加缺失的注解
            addMethodAnnotationsIfMissing(cu, existingMethod, mdMethod);
        }
    }

    private ClassOrInterfaceDeclaration findTypeByName(CompilationUnit cu, String typeName) {
        Optional<ClassOrInterfaceDeclaration> optional = cu.getClassByName(typeName);
        if (optional.isPresent()) {
            return optional.get();
        } else {
            return cu.getInterfaceByName(typeName).orElse(null);
        }
    }

    private void createNewFieldWithJavaParser(CompilationUnit cu, MdFile mdFile, MdField mdField) {
        try {
            FieldDeclaration field = GenerateByJavaParser.generateField(mdFile, mdField);
            ClassOrInterfaceDeclaration typeDeclaration = findTypeByName(cu, mdFile.getName());
            if (typeDeclaration != null) {
                typeDeclaration.addMember(field);
            }
        } catch (Exception e) {
            LOG.warn("Failed to create field: " + mdField.getName(), e);
        }
    }

    private void addFieldAnnotationsIfMissing(CompilationUnit cu, PsiField existingField, MdField mdField) {
        if (mdField.getAnnotations() == null || mdField.getAnnotations().isEmpty()) {
            return;
        }

        // 获取现有注解
        Set<String> existingAnnotations = new HashSet<>();
        for (PsiAnnotation annotation : existingField.getAnnotations()) {
            existingAnnotations.add(annotation.getQualifiedName());
        }

        // 添加缺失的注解
        for (MdAnnotation annotation : mdField.getAnnotations()) {
            String annotationName = annotation.getName();
            if (!existingAnnotations.contains(annotationName)) {
                // 使用JavaParser在字段上添加注解
                addAnnotationToField(cu, existingField.getName(), annotation);
            }
        }
    }

    private void addMethodAnnotationsIfMissing(CompilationUnit cu, PsiMethod existingMethod, MdMethod mdMethod) {
        if (mdMethod.getAnnotations() == null || mdMethod.getAnnotations().isEmpty()) {
            return;
        }

        // 获取现有注解
        Set<String> existingAnnotations = new HashSet<>();
        for (PsiAnnotation annotation : existingMethod.getAnnotations()) {
            existingAnnotations.add(annotation.getQualifiedName());
        }

        // 添加缺失的注解
        for (MdAnnotation annotation : mdMethod.getAnnotations()) {
            String annotationName = annotation.getName();
            if (!existingAnnotations.contains(annotationName)) {
                // 使用JavaParser在方法上添加注解
                addAnnotationToMethod(cu, existingMethod.getName(), annotation);
            }
        }
    }

    private void addAnnotationToField(CompilationUnit cu, String fieldName, MdAnnotation annotation) {
        cu.getClassByName(cu.getPrimaryTypeName().orElse(""))
                .ifPresent(classDecl -> {
                    classDecl.getFieldByName(fieldName)
                            .ifPresent(field -> {
                                try {
                                    AnnotationExpr annotationExpr = StaticJavaParser.parseAnnotation(annotation.toJavaString());
                                    field.addAnnotation(annotationExpr);
                                } catch (Exception e) {
                                    LOG.warn("Failed to add annotation to field: " + fieldName, e);
                                }
                            });
                });
    }

    private void addAnnotationToMethod(CompilationUnit cu, String methodName, MdAnnotation annotation) {
        cu.getClassByName(cu.getPrimaryTypeName().orElse(""))
                .ifPresent(classDecl -> {
                    classDecl.getMethodsByName(methodName).forEach(method -> {
                        try {
                            AnnotationExpr annotationExpr = StaticJavaParser.parseAnnotation(annotation.toJavaString());
                            method.addAnnotation(annotationExpr);
                        } catch (Exception e) {
                            LOG.warn("Failed to add annotation to method: " + methodName, e);
                        }
                    });
                });
    }

    private PsiMethod findMethodBySignature(PsiClass psiClass, MdMethod mdMethod) {
        PsiMethod[] methods = psiClass.findMethodsByName(mdMethod.getName(), false);
        return methods.length > 0 ? methods[0] : null;
    }
}
