package io.matrix.ide.plugin.psi;

import com.intellij.openapi.compiler.CompileScope;
import com.intellij.openapi.compiler.CompilerManager;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleUtilCore;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.roots.CompilerModuleExtension;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.roots.OrderEntry;
import com.intellij.openapi.roots.OrderRootType;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.*;
import com.intellij.psi.impl.source.PsiExtensibleClass;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.util.containers.ContainerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author Plushnikov Michail
 */
public final class PsiClassUtil {

    /**
     * Workaround to get all of original Methods of the psiClass, without calling PsiAugmentProvider infinitely
     *
     * @param psiClass psiClass to collect all of methods from
     * @return all intern methods of the class
     */
    @NotNull
    public static Collection<PsiMethod> collectClassMethodsIntern(@NotNull PsiClass psiClass) {
        if (psiClass instanceof PsiExtensibleClass psiExtensibleClass) {
            return new ArrayList<>(psiExtensibleClass.getOwnMethods());
        } else {
            return filterPsiElements(psiClass, PsiMethod.class);
        }
    }

    /**
     * Workaround to get all of original Fields of the psiClass, without calling PsiAugmentProvider infinitely
     *
     * @param psiClass psiClass to collect all of fields from
     * @return all intern fields of the class
     */
    @NotNull
    public static Collection<PsiField> collectClassFieldsIntern(@NotNull PsiClass psiClass) {
        if (psiClass instanceof PsiExtensibleClass psiExtensibleClass) {
            return psiExtensibleClass.getOwnFields();
        } else {
            return filterPsiElements(psiClass, PsiField.class);
        }
    }

    /**
     * Workaround to get all of original inner classes of the psiClass, without calling PsiAugmentProvider infinitely
     *
     * @param psiClass psiClass to collect all inner classes from
     * @return all inner classes of the class
     */
    @NotNull
    public static Collection<PsiClass> collectInnerClassesIntern(@NotNull PsiClass psiClass) {
        if (psiClass instanceof PsiExtensibleClass psiExtensibleClass) {
            return psiExtensibleClass.getOwnInnerClasses();
        } else {
            return filterPsiElements(psiClass, PsiClass.class);
        }
    }

    @NotNull
    public static Collection<PsiMember> collectClassMemberIntern(@NotNull PsiClass psiClass) {
        return Arrays.stream(psiClass.getChildren()).filter(e -> e instanceof PsiField || e instanceof PsiMethod).map(PsiMember.class::cast).collect(Collectors.toList());
    }

    private static <T extends PsiElement> Collection<T> filterPsiElements(@NotNull PsiClass psiClass, @NotNull Class<T> desiredClass) {
        return Arrays.stream(psiClass.getChildren()).filter(desiredClass::isInstance).map(desiredClass::cast).collect(Collectors.toList());
    }

    @NotNull
    public static Collection<PsiMethod> collectClassConstructorIntern(@NotNull PsiClass psiClass) {
        final Collection<PsiMethod> psiMethods = collectClassMethodsIntern(psiClass);
        return ContainerUtil.filter(psiMethods, PsiMethod::isConstructor);
    }

    @NotNull
    public static Collection<PsiMethod> collectClassStaticMethodsIntern(@NotNull PsiClass psiClass) {
        final Collection<PsiMethod> psiMethods = collectClassMethodsIntern(psiClass);
        return ContainerUtil.filter(psiMethods, psiMethod -> psiMethod.hasModifierProperty(PsiModifier.STATIC));
    }

    public static boolean hasSuperClass(@NotNull final PsiClass psiClass) {
        final PsiClass superClass = psiClass.getSuperClass();
        return (null != superClass && !CommonClassNames.JAVA_LANG_OBJECT.equals(superClass.getQualifiedName())
                || !superTypesIsEmptyOrObjectOnly(psiClass));
    }

    private static boolean superTypesIsEmptyOrObjectOnly(@NotNull final PsiClass psiClass) {
        // It returns abstract classes, but also Object.
        final PsiClassType[] superTypes = psiClass.getSuperTypes();
        return superTypes.length != 1 || CommonClassNames.JAVA_LANG_OBJECT.equals(superTypes[0].getCanonicalText());
    }

    @NotNull
    public static PsiClassType getWildcardClassType(@NotNull PsiClass psiClass) {
        final PsiElementFactory elementFactory = JavaPsiFacade.getElementFactory(psiClass.getProject());
        if (psiClass.hasTypeParameters()) {
            PsiType[] wildcardTypes = new PsiType[psiClass.getTypeParameters().length];
            Arrays.fill(wildcardTypes, PsiWildcardType.createUnbounded(psiClass.getManager()));
            return elementFactory.createType(psiClass, wildcardTypes);
        }
        return elementFactory.createType(psiClass);
    }

    /**
     * Creates a PsiType for a PsiClass enriched with generic substitution information if available
     */
    @NotNull
    public static PsiClassType getTypeWithGenerics(@NotNull PsiClass psiClass) {
        final PsiElementFactory factory = JavaPsiFacade.getElementFactory(psiClass.getProject());
        if (psiClass.hasTypeParameters()) {
            final PsiType[] psiTypes = Stream.of(psiClass.getTypeParameters()).map(factory::createType).toArray(PsiType[]::new);
            return factory.createType(psiClass, psiTypes);
        } else {
            return factory.createType(psiClass);
        }
    }

    /**
     * Workaround to get inner class of the psiClass, without calling PsiAugmentProvider infinitely
     *
     * @param psiClass psiClass to search for inner class
     * @return inner class if found
     */
    public static Optional<PsiClass> getInnerClassInternByName(@NotNull PsiClass psiClass, @NotNull String className) {
        Collection<PsiClass> innerClasses = collectInnerClassesIntern(psiClass);
        return innerClasses.stream().filter(innerClass -> className.equals(innerClass.getName())).findAny();
    }

    public static Collection<String> getNames(Collection<? extends PsiMember> psiMembers) {
        return psiMembers.stream().map(PsiMember::getName).collect(Collectors.toSet());
    }

    public static PsiClass getPsiClass(Project project, String fqn) {
        return JavaPsiFacade.getInstance(project).findClass(fqn, GlobalSearchScope.allScope(project));
    }

    public static String getQualifiedName(@NotNull PsiClass psiClass) {
        Module module = ModuleUtilCore.findModuleForPsiElement(psiClass);
        return psiClass != null ? String.format("%s:%s", module.getName(), psiClass.getQualifiedName()) : null;
    }

    public static String getQualifiedName(PsiFile psiFile) {
        if (psiFile instanceof PsiJavaFile javaFile) {
            PsiClass[] classes = javaFile.getClasses();
            if (null == classes || classes.length == 0) {
                return null;
            }
            return getQualifiedName(classes[0]);
        }
        return null;
    }

    public static Class<?> toClass(PsiClass psiClass, Project project) {
        if (psiClass == null || project == null) {
            return null;
        }
        
        // 检查是否已编译
        Module module = ModuleUtilCore.findModuleForPsiElement(psiClass);
        if (module == null) {
            return null;
        }
        
        // 检查编译状态 - 修正方法调用
        CompilerManager compilerManager = CompilerManager.getInstance(project);
        CompileScope moduleScope = compilerManager.createModuleCompileScope(module, false);
        if (!compilerManager.isUpToDate(moduleScope)) {
            // 模块未编译完成，返回null或触发编译
            return null;
        }
        
        try {
            String qualifiedName = psiClass.getQualifiedName();
            if (qualifiedName == null) {
                return null;
            }
            
            // 使用项目的ClassLoader
            ClassLoader projectClassLoader = getProjectClassLoader(module, project);
            if (projectClassLoader == null) {
                return null;
            }
            return projectClassLoader.loadClass(qualifiedName);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 获取项目的ClassLoader，包含编译输出目录和依赖库
     */
    @Nullable
    private static ClassLoader getProjectClassLoader(Module module, Project project) {
        try {
            List<URL> urls = new ArrayList<>();
            
            // 添加模块的编译输出目录
            CompilerModuleExtension compilerExtension = CompilerModuleExtension.getInstance(module);
            if (compilerExtension != null) {
                // 添加生产代码输出目录
                VirtualFile outputDirectory = compilerExtension.getCompilerOutputPath();
                if (outputDirectory != null) {
                    urls.add(new File(outputDirectory.getPath()).toURI().toURL());
                }
                
                // 添加测试代码输出目录
                VirtualFile testOutputDirectory = compilerExtension.getCompilerOutputPathForTests();
                if (testOutputDirectory != null) {
                    urls.add(new File(testOutputDirectory.getPath()).toURI().toURL());
                }
            }
            
            // 添加模块依赖的库
            ModuleRootManager rootManager = ModuleRootManager.getInstance(module);
            OrderEntry[] orderEntries = rootManager.getOrderEntries();
            
            for (OrderEntry orderEntry : orderEntries) {
                VirtualFile[] files = orderEntry.getFiles(OrderRootType.CLASSES);
                for (VirtualFile file : files) {
                    if (file.isValid()) {
                        urls.add(new File(file.getPath()).toURI().toURL());
                    }
                }
            }
            
            // 创建URLClassLoader
            return new URLClassLoader(urls.toArray(new URL[0]), PsiClassUtil.class.getClassLoader());
            
        } catch (MalformedURLException e) {
            return null;
        }
    }
}
