package io.matrix.ide.plugin.idea.inspection.yaml;

import com.intellij.codeInspection.LocalQuickFix;
import com.intellij.codeInspection.ProblemHighlightType;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.psi.PsiElementVisitor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.yaml.psi.YAMLKeyValue;
import org.jetbrains.yaml.psi.YAMLMapping;
import org.jetbrains.yaml.psi.YamlPsiElementVisitor;

public class MatrixYamlVisitor extends AbstractCheckYamlInspection {
    @Override
    protected PsiElementVisitor doBuildVisitor(ProblemsHolder holder) {
        return new YamlPsiElementVisitor() {
            public void visitMapping(@NotNull YAMLMapping mapping) {
                for (YAMLKeyValue keyVal : mapping.getKeyValues()) {
                    if (keyVal.getValue() == null) {
                        holder.registerProblem(keyVal, "此项为必填项", ProblemHighlightType.GENERIC_ERROR_OR_WARNING, new LocalQuickFix[0]);
                    } else {
                        String value = keyVal.getValue().getText().trim();
                        if ("".equals(value) || "null".equals(value)) {
                            holder.registerProblem(keyVal, "此项为必填项", ProblemHighlightType.GENERIC_ERROR_OR_WARNING, new LocalQuickFix[0]);
                        }
                    }
                }
            }
        };
    }
}
