package io.matrix.ide.plugin.idea.inspection;

import com.intellij.codeInspection.AbstractBaseJavaLocalInspectionTool;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleUtilCore;
import com.intellij.psi.PsiElementVisitor;
import io.matrix.ide.plugin.util.MtLibraryUtil;
import org.jetbrains.annotations.NotNull;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/1
 * @description 描述
 */
public abstract class MtJavaInspectionBase extends AbstractBaseJavaLocalInspectionTool {
    @Override
    public final @NotNull PsiElementVisitor buildVisitor(@NotNull ProblemsHolder holder, boolean isOnTheFly) {
        Module module = ModuleUtilCore.findModuleForFile(holder.getFile());
        if (!MtLibraryUtil.hasMatrixClasses(module)) {
            return PsiElementVisitor.EMPTY_VISITOR;
        }
        return createVisitor(holder, isOnTheFly);
    }

    @NotNull
    protected abstract PsiElementVisitor createVisitor(@NotNull ProblemsHolder holder, boolean isOnTheFly);
}
