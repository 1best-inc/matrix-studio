package io.matrix.ide.plugin.idea.problem;

import com.intellij.codeInspection.ProblemHighlightType;
import com.intellij.codeInspection.util.InspectionMessage;
import io.matrix.ide.plugin.MatrixBundle;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/1
 * @description 描述
 */
public class ProblemValidationSink implements ProblemSink {
    private final Set<MatrixProblem> problems = new HashSet<>();
    private boolean validationFailed = false;

    @Override
    public boolean deepValidation() {
        return true;
    }

    @Override
    public boolean success() {
        return !validationFailed;
    }

    @Override
    public void markFailed() {
        validationFailed = true;
    }

    public Set<MatrixProblem> getProblems() {
        return problems;
    }

    @Override
    public MatrixProblemInstance addWarningMessage(@NotNull String key, Object @NotNull ... params) {
        return addProblem(MatrixBundle.message(key, params), ProblemHighlightType.GENERIC_ERROR_OR_WARNING);
    }

    @Override
    public MatrixProblemInstance addErrorMessage(@NotNull String key, Object @NotNull ... params) {
        return addProblem(MatrixBundle.message(key, params), ProblemHighlightType.GENERIC_ERROR);
    }

    private MatrixProblemInstance addProblem(@InspectionMessage String message,
                                             ProblemHighlightType highlightType) {
        final MatrixProblemInstance MatrixProblem = new MatrixProblemInstance(message, highlightType);
        problems.add(MatrixProblem);
        return MatrixProblem;
    }
}
