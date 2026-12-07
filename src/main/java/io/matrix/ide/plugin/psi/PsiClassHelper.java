package io.matrix.ide.plugin.psi;

import cn.hutool.core.util.StrUtil;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.impl.ModuleManagerEx;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.*;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.refactoring.PackageWrapper;
import io.matrix.ide.plugin.MatrixClassNames;
import io.matrix.ide.plugin.template.GenerateByTemplateUtil;
import io.matrix.model.StringExt;
import io.matrix.model.element.MdField;
import io.matrix.model.element.MdInput;
import io.matrix.model.element.MdMethod;
import io.matrix.model.file.MdFile;
import io.matrix.model.module.MdModule;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Optional;

public final class PsiClassHelper {
    private static final Logger LOG = Logger.getInstance(PsiClassHelper.class);

    public static void rebuildClass(PsiClass psiClass, MdFile meta) {
        rebuildMember(psiClass.getProject(), psiClass, meta);
    }

    public static PsiClass getClassFrom(PsiFile psiFile) {
        if (psiFile instanceof PsiJavaFile javaFile) {
            return PsiTreeUtil.findChildOfType(javaFile, PsiClass.class);
        }
        return null;
    }

    public static void rebuildMember(Project project, PsiClass psiClass, MdFile file) {
        if (null == file) {
            return;
        }
        if (file.getFields() != null) {
            for (MdField field : file.getFields()) {
                PsiField psiField = psiClass.findFieldByName(field.getName(), false);
                if (null == psiField) {
                    addImport(project, (PsiJavaFile) psiClass.getContainingFile(), field.getType());
                    psiField = GenerateByTemplateUtil.generateField(project, psiClass, file, field);
                    psiClass.add(psiField);
                }
            }
        }
        if (file.getMethods() != null) {
            for (MdMethod method : file.getMethods()) {
                try {
                    PsiMethod psiMethod = PsiMethodUtil.findMethod2(psiClass, method);
                    if (null == psiMethod) {
                        addImport(project, (PsiJavaFile) psiClass.getContainingFile(), method);
                        psiMethod = GenerateByTemplateUtil.generateMethod(project, psiClass, file, method);
                        psiClass.add(psiMethod);
                    }
                } catch (Exception e) {
                    LOG.error("addImport error", e);
                }
            }
        }
    }

    private static void addImport(Project project, PsiJavaFile psiJavaFile, MdMethod mdMethod) {
        if (mdMethod.getReturnType() != null && !"void".equals(mdMethod.getReturnType())) {
            addImport(project, psiJavaFile, mdMethod.getReturnType());
        }
        if (mdMethod.getInputs() != null) {
            for (MdInput input : mdMethod.getInputs()) {
                addImport(project, psiJavaFile, input.getTypeCanonicalText());
            }
        }
    }

    public static void cleanAnnotation(PsiClass psiClass, MdFile meta) {
        // 清理类上的Annotation
        if (null == meta) {
            PsiAnnotationUtil.deleteAnnotation(psiClass, MatrixClassNames.DOMAIN_CLASSES);
        }
    }

    public static PsiClass findClassBy(Project project, MdFile mdFile) {
        MdModule module = mdFile.getModule();
        String moduleName = null == module ? null : module.getName();
        GlobalSearchScope searchScope = getSearchScope(moduleName, project);
        String qname = mdFile.getQname();
        String fqn = StringExt.substringAfterLast(qname, ":", qname);
        return JavaPsiFacade.getInstance(project)
                .findClass(fqn, searchScope);
    }

    public static GlobalSearchScope getSearchScope(String moduleName, Project project) {
        if (null == moduleName) {
            return GlobalSearchScope.allScope(project);
        }
        ModuleManagerEx moduleManager = ModuleManagerEx.getInstanceEx(project);
        Module module = moduleManager.findModuleByName(moduleName);
        if (null == module) {
            return GlobalSearchScope.allScope(project);
        }
        return GlobalSearchScope.moduleScope(module);
    }

    public static PsiDirectory findResourceDir(Project project, String moduleName, String subDir) {
        // moduleName 为空在项目根目录下查找
        if (StrUtil.isBlank(moduleName)) {
            PsiManager psiManager = PsiManager.getInstance(project);
            VirtualFile baseDir = project.getBaseDir();
            if (baseDir == null) {
                return null;
            }
            PsiDirectory psiBaseDir = psiManager.findDirectory(baseDir);
            if (psiBaseDir == null) {
                return null;
            }
            
            // 如果没有指定子目录，直接返回项目根目录
            if (StringExt.isBlank(subDir)) {
                return psiBaseDir;
            }
            
            // 在项目根目录下查找或创建子目录
            PsiDirectory current = psiBaseDir;
            for (String dir : subDir.split("/")) {
                if (StringExt.isBlank(dir)) {
                    continue;
                }
                PsiDirectory subDirectory = current.findSubdirectory(dir);
                if (subDirectory == null) {
                    try {
                        subDirectory = current.createSubdirectory(dir);
                    } catch (Exception e) {
                        LOG.warn("Failed to create directory: " + dir, e);
                        return null;
                    }
                }
                current = subDirectory;
            }
            
            return current;
        }

        // 从模块 resources 代码根下找子目录
        ModuleManagerEx moduleManager = ModuleManagerEx.getInstanceEx(project);
        Module module = moduleManager.findModuleByName(moduleName);
        if (module == null) {
            return null;
        }
        
        // 获取Module的资源根目录
        VirtualFile[] resourceRoots = ModuleRootManager.getInstance(module).getSourceRoots(true);
        if (resourceRoots.length == 0) {
            return null;
        }
        
        // 找到resources目录
        VirtualFile resourceRoot = null;
        for (VirtualFile root : resourceRoots) {
            String path = root.getPath();
            if (path.contains("resources") && !path.contains("test")) {
                resourceRoot = root;
                break;
            }
        }
        
        if (resourceRoot == null && resourceRoots.length > 0) {
            resourceRoot = resourceRoots[0]; // 如果没找到resources目录，使用第一个资源根目录
        }
        
        if (resourceRoot == null) {
            return null;
        }
        
        PsiManager psiManager = PsiManager.getInstance(project);
        PsiDirectory baseDir = psiManager.findDirectory(resourceRoot);
        if (baseDir == null) {
            return null;
        }
        
        // 如果没有指定子目录，直接返回资源根目录
        if (StringExt.isBlank(subDir)) {
            return baseDir;
        }
        
        // 创建或查找子目录
        PsiDirectory current = baseDir;
        for (String dir : subDir.split("/")) {
            if (StringExt.isBlank(dir)) {
                continue;
            }
            PsiDirectory subDirectory = current.findSubdirectory(dir);
            if (subDirectory == null) {
                subDirectory = current.createSubdirectory(dir);
            }
            current = subDirectory;
        }
        
        return current;
    }

    public static PsiDirectory findDirectoryBy(Project project, String moduleName, String packageName) {
        // moduleName 为空在项目根目录下查找
        if (StrUtil.isBlank(moduleName)) {
            PsiManager psiManager = PsiManager.getInstance(project);
            VirtualFile baseDir = project.getBaseDir();
            if (baseDir == null) {
                return null;
            }
            PsiDirectory psiBaseDir = psiManager.findDirectory(baseDir);
            if (psiBaseDir == null) {
                return null;
            }

            // 如果没有指定子目录，直接返回项目根目录
            if (StringExt.isBlank(packageName)) {
                return psiBaseDir;
            }

            // 在项目根目录下查找或创建子目录
            PsiDirectory current = psiBaseDir;
            for (String dir : packageName.split("/")) {
                if (StringExt.isBlank(dir)) {
                    continue;
                }
                PsiDirectory subDirectory = current.findSubdirectory(dir);
                if (subDirectory == null) {
                    try {
                        subDirectory = current.createSubdirectory(dir);
                    } catch (Exception e) {
                        LOG.warn("Failed to create directory: " + dir, e);
                        return null;
                    }
                }
                current = subDirectory;
            }

            return current;
        }

        ModuleManagerEx moduleManager = ModuleManagerEx.getInstanceEx(project);
        Module module = moduleManager.findModuleByName(moduleName);
        final PsiManager psiManager = PsiManager.getInstance(project);
        final PackageWrapper packageWrapper = new PackageWrapper(psiManager, packageName);
        PsiDirectory[] directories = packageWrapper.getDirectories(module.getModuleScope());
        if (directories.length > 0) {
            return directories[0];
        }
        return createPackageIfNotExists(module, packageName);
    }

    // 在指定Module下创建包
    private static PsiDirectory createPackageIfNotExists(Module module, String packageName) {
        if (StringExt.isBlank(packageName)) {
            return null;
        }

        // 获取Module的源代码根目录
        VirtualFile[] sourceRoots = ModuleRootManager.getInstance(module).getSourceRoots(false);
        if (sourceRoots.length == 0) {
            return null;
        }

        // 找到第一个合适的源码根目录
        VirtualFile sourceRoot = null;
        for (VirtualFile root : sourceRoots) {
            String path = root.getPath();
            if (!path.contains("generated-sources")) {
                sourceRoot = root;
                break;
            }
        }

        if (sourceRoot == null) {
            sourceRoot = sourceRoots[0]; // 如果没找到合适的，使用第一个
        }

        PsiManager psiManager = PsiManager.getInstance(module.getProject());
        PsiDirectory baseDir = psiManager.findDirectory(sourceRoot);
        if (baseDir == null) {
            return null;
        }

        PsiDirectory current = baseDir;
        for (String dir : packageName.split("\\.")) {
            PsiDirectory subDir = current.findSubdirectory(dir);
            if (subDir == null) {
                subDir = current.createSubdirectory(dir);
            }
            current = subDir;
        }
        return current;
    }

    public static boolean isElementWithinInterface(@Nullable PsiElement element) {
        if (element instanceof PsiClass && ((PsiClass) element).isInterface()) {
            return true;
        }
        PsiClass type = PsiTreeUtil.getParentOfType(element, PsiClass.class);
        return Optional.ofNullable(type).isPresent() && type.isInterface();
    }

    public static void addImport(Project project, PsiJavaFile psiJavaFile, String importFQN) {
        if (StringExt.isBlank(importFQN)) {
            return;
        }

        PsiElementFactory factory = JavaPsiFacade.getElementFactory(project);
        PsiImportList importList = psiJavaFile.getImportList();
        if (importList == null) {
            return;
        }

        // 检查是否已存在相同的导入
        if (importList.findSingleClassImportStatement(importFQN) != null) {
            return;
        }

        try {
            PsiClass psiClass = factory.createTypeByFQClassName(importFQN).resolve();
            if (psiClass != null) {
                importList.add(factory.createImportStatement(psiClass));
            }
        } catch (Exception e) {
            LOG.warn("Failed to add import for: " + importFQN, e);
        }
    }

    public static void deleteImport(PsiJavaFile psiJavaFile, String... annotationFQNs) {
        PsiImportList importList = psiJavaFile.getImportList();
        if (importList == null) {
            return;
        }
        for (String annotationFQN : annotationFQNs) {
            PsiImportStatementBase importStatement = importList.findSingleClassImportStatement(annotationFQN);
            if (importStatement != null) {
                importStatement.delete();
            }
        }
    }

    public static void addImports(Project project, PsiJavaFile psiJavaFile, Collection<String> imports) {
        for (String importFQN : imports) {
            if (StringExt.isBlank(importFQN)) {
                continue;
            }
            addImport(project, psiJavaFile, importFQN);
        }
    }

    public static void addImports(Project project, PsiClass psiClass, Collection<String> imports) {
        if (imports == null || imports.isEmpty() || psiClass == null) {
            return;
        }

        PsiFile containingFile = psiClass.getContainingFile();
        if (!(containingFile instanceof PsiJavaFile javaFile)) {
            return;
        }

        addImports(project, javaFile, imports);
    }
}
