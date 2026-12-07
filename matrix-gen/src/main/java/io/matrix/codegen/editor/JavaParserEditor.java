package io.matrix.codegen.editor;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.body.*;
import com.github.javaparser.ast.expr.AnnotationExpr;
import io.matrix.codegen.CodeAccess;
import io.matrix.codegen.CodeEditor;
import io.matrix.codegen.GeneratedFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class JavaParserEditor implements CodeEditor {

    @Override
    public String maintain(GeneratedFile file, CodeAccess writer) {
        try {
            // 1. 获取相对路径
            String relativePath = file.getPath();
            
            // 2. 检查文件是否存在
            if (writer.exists(file, relativePath)) {
                // 文件已存在，进行代码合并
                return mergeAndFormat(file, writer, relativePath);
            } else {
                // 文件不存在，直接美化新生成的代码
                return formatCode(file);
            }
        } catch (IOException e) {
            // 如果检查失败，返回原始内容
            return file.getContent();
        }
    }

    /**
     * 代码合并并美化
     */
    private String mergeAndFormat(GeneratedFile file, CodeAccess writer, String relativePath) {
        try {
            // 读取现有代码
            String existingContent = writer.read(file, relativePath);
            CompilationUnit existingCu = StaticJavaParser.parse(existingContent);
            
            // 解析新生成的代码
            CompilationUnit newCu = StaticJavaParser.parse(file.getContent());
            
            // 合并代码
            CompilationUnit mergedCu = mergeCompilationUnits(existingCu, newCu);
            
            // 添加生成的 imports
            addGeneratedImports(mergedCu, file.getImports());
            
            return mergedCu.toString();
        } catch (Exception e) {
            // 如果合并失败，返回美化后的新代码
            return formatCode(file);
        }
    }

    /**
     * 合并两个 CompilationUnit
     */
    private CompilationUnit mergeCompilationUnits(CompilationUnit existing, CompilationUnit newUnit) {
        // 合并导入语句
        mergeImports(existing, newUnit);
        
        // 获取现有代码的类型列表
        List<TypeDeclaration<?>> existingTypes = existing.getTypes();
        List<TypeDeclaration<?>> newTypes = newUnit.getTypes();
        
        // 如果现有代码没有类型，添加新生成的所有类型
        if (existingTypes.isEmpty()) {
            newTypes.forEach(type -> existing.addType(type.clone()));
            return existing;
        }
        
        // 合并类型（按名称匹配）
        for (TypeDeclaration<?> newType : newTypes) {
            String newTypeName = newType.getNameAsString();
            boolean found = false;
            
            for (TypeDeclaration<?> existingType : existingTypes) {
                String existingTypeName = existingType.getNameAsString();
                
                if (newTypeName.equals(existingTypeName)) {
                    // 类型名称相同，合并成员
                    mergeClasses(existingType, newType);
                    found = true;
                    break;
                }
            }
            
            // 如果现有代码中没有该类型，添加新类型
            if (!found) {
                existing.addType(newType.clone());
            }
        }
        
        return existing;
    }

    /**
     * 合并导入语句
     */
    private void mergeImports(CompilationUnit existing, CompilationUnit newUnit) {
        Set<String> existingImports = existing.getImports().stream()
                .map(ImportDeclaration::toString)
                .collect(Collectors.toSet());
        
        newUnit.getImports().forEach(newImport -> {
            String importStr = newImport.toString();
            if (!existingImports.contains(importStr)) {
                existing.addImport(newImport.getNameAsString());
            }
        });
    }

    /**
     * 合并类成员
     */
    private void mergeClasses(TypeDeclaration<?> existingClass, TypeDeclaration<?> newClass) {
        // 合并字段
        mergeFields(existingClass, newClass);
        
        // 合并方法
        mergeMethods(existingClass, newClass);
        
        // 合并内部类
        mergeInnerClasses(existingClass, newClass);
        
        // 合并注解
        mergeAnnotations(existingClass, newClass);
    }

    /**
     * 合并字段
     */
    private void mergeFields(TypeDeclaration<?> existingClass, TypeDeclaration<?> newClass) {
        Set<String> existingFieldNames = existingClass.getFields().stream()
                .map(f -> f.getVariable(0).getNameAsString())
                .collect(Collectors.toSet());
        
        newClass.getFields().forEach(newField -> {
            String fieldName = newField.getVariable(0).getNameAsString();
            if (!existingFieldNames.contains(fieldName)) {
                existingClass.addMember(newField.clone());
            }
        });
    }

    /**
     * 合并方法
     */
    private void mergeMethods(TypeDeclaration<?> existingClass, TypeDeclaration<?> newClass) {
        Set<String> existingMethodSignatures = existingClass.getMethods().stream()
                .map(this::getMethodSignature)
                .collect(Collectors.toSet());
        
        newClass.getMethods().forEach(newMethod -> {
            String signature = getMethodSignature(newMethod);
            if (!existingMethodSignatures.contains(signature)) {
                existingClass.addMember(newMethod.clone());
            }
        });
    }

    /**
     * 获取方法签名（用于比较）
     */
    private String getMethodSignature(MethodDeclaration method) {
        StringBuilder sb = new StringBuilder();
        sb.append(method.getModifiers()).append(" ");
        sb.append(method.getType().toString()).append(" ");
        sb.append(method.getNameAsString());
        sb.append("(");
        sb.append(method.getParameters().stream()
                .map(p -> p.getType().toString())
                .collect(Collectors.joining(", ")));
        sb.append(")");
        return sb.toString();
    }

    /**
     * 合并内部类
     */
    private void mergeInnerClasses(TypeDeclaration<?> existingClass, TypeDeclaration<?> newClass) {
        Set<String> existingInnerClassNames = existingClass.getMembers().stream()
                .filter(m -> m instanceof TypeDeclaration)
                .map(m -> ((TypeDeclaration<?>) m).getNameAsString())
                .collect(Collectors.toSet());
        
        newClass.getMembers().stream()
                .filter(m -> m instanceof TypeDeclaration)
                .forEach(m -> {
                    String name = ((TypeDeclaration<?>) m).getNameAsString();
                    if (!existingInnerClassNames.contains(name)) {
                        existingClass.addMember(m.clone());
                    }
                });
    }

    /**
     * 合并注解
     */
    private void mergeAnnotations(TypeDeclaration<?> existingClass, TypeDeclaration<?> newClass) {
        Set<String> existingAnnotations = existingClass.getAnnotations().stream()
                .map(AnnotationExpr::toString)
                .collect(Collectors.toSet());
        
        newClass.getAnnotations().forEach(newAnnotation -> {
            String annotationStr = newAnnotation.toString();
            if (!existingAnnotations.contains(annotationStr)) {
                existingClass.addAnnotation(newAnnotation.clone());
            }
        });
    }

    /**
     * 添加生成的 imports
     */
    private void addGeneratedImports(CompilationUnit cu, Set<String> imports) {
        if (CollUtil.isNotEmpty(imports)) {
            imports.stream()
                    .filter(StrUtil::isNotBlank)
                    .forEach(cu::addImport);
        }
    }

    /**
     * 美化代码
     */
    private String formatCode(GeneratedFile file) {
        try {
            CompilationUnit cu = StaticJavaParser.parse(file.getContent());
            addGeneratedImports(cu, file.getImports());
            return cu.toString();
        } catch (Exception e) {
            return file.getContent();
        }
    }

    @Override
    public boolean exists(GeneratedFile file, CodeAccess writer) {
        try {
            return writer.exists(file, file.getPath());
        } catch (IOException e) {
            return false;
        }
    }
}
