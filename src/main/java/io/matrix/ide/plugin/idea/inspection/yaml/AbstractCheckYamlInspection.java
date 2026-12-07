package io.matrix.ide.plugin.idea.inspection.yaml;

import com.intellij.codeInspection.LocalInspectionTool;
import com.intellij.codeInspection.LocalInspectionToolSession;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.psi.PsiElementVisitor;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractCheckYamlInspection extends LocalInspectionTool {

    public PsiElementVisitor buildVisitor(@NotNull ProblemsHolder holder, boolean isOnTheFly, @NotNull LocalInspectionToolSession session) {

        return PsiElementVisitor.EMPTY_VISITOR;
    }

    protected abstract PsiElementVisitor doBuildVisitor(ProblemsHolder problemsHolder);
}
