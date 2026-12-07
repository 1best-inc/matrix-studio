package io.matrix.ide.plugin.idea.problem;

import com.intellij.codeInspection.LocalQuickFix;
import com.intellij.codeInspection.ProblemHighlightType;
import com.intellij.codeInspection.util.InspectionMessage;

import java.util.function.Supplier;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @description 描述
 */
public interface MatrixProblem {
    MatrixProblem BLACKHOLE = new MatrixProblem() {
        @Override
        public void withLocalQuickFixes(Supplier<LocalQuickFix>... quickFixSuppliers) {
        }

        @Override
        public ProblemHighlightType getHighlightType() {
            return ProblemHighlightType.INFORMATION;
        }

        @Override
        public LocalQuickFix[] getQuickFixes() {
            return LocalQuickFix.EMPTY_ARRAY;
        }

        @Override
        public String getMessage() {
            return null;
        }
    };

    void withLocalQuickFixes(Supplier<LocalQuickFix>... quickFixSuppliers);

    ProblemHighlightType getHighlightType();

    LocalQuickFix[] getQuickFixes();

    @InspectionMessage
    String getMessage();
}
