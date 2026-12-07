package io.matrix.ide.plugin.idea.problem;

import org.jetbrains.annotations.NotNull;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/1
 * @description 描述
 */
public class ProblemProcessingSink implements ProblemSink {

    private boolean validationFailed = false;

    @Override
    public boolean deepValidation() {
        return false;
    }

    @Override
    public boolean success() {
        return !validationFailed;
    }

    @Override
    public void markFailed() {
        validationFailed = true;
    }

    @Override
    public MatrixProblem addWarningMessage(@NotNull String key, Object @NotNull ... params) {
        return MatrixProblem.BLACKHOLE;
    }

    @Override
    public MatrixProblem addErrorMessage(@NotNull String key, Object @NotNull ... params) {
        return MatrixProblem.BLACKHOLE;
    }
}
