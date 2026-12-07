package io.matrix.ide.plugin.util;

import com.intellij.java.library.JavaLibraryUtil;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/1
 * @description 描述
 */
public final class MtLibraryUtil {

    public static boolean hasMatrixLibrary(@NotNull Project project) {
        if (project.isDefault() || !project.isInitialized()) {
            return false;
        }

        return JavaLibraryUtil.hasLibraryJar(project, "io.matrix:lang");
    }

    public static boolean hasTkLibrary(@NotNull Project project) {
        if (project.isDefault() || !project.isInitialized()) {
            return false;
        }

        return JavaLibraryUtil.hasLibraryJar(project, "com.zto.bbd:kernel-dal-tk");
    }

    public static boolean hasMpLibrary(@NotNull Project project) {
        if (project.isDefault() || !project.isInitialized()) {
            return false;
        }

        return JavaLibraryUtil.hasLibraryJar(project, "com.zto.bbd:kernel-dal-mp");
    }

    public static boolean hasMatrixClasses(@NotNull Module module) {
        return true;
    }
}
