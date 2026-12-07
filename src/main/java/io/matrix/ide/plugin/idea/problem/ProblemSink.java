package io.matrix.ide.plugin.idea.problem;

import io.matrix.ide.plugin.MatrixBundle;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.PropertyKey;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/1
 * @description 描述
 */
public interface ProblemSink {
    boolean deepValidation();

    boolean success();

    void markFailed();

    MatrixProblem addWarningMessage(@NotNull @PropertyKey(resourceBundle = MatrixBundle.PATH_TO_BUNDLE) String key, Object @NotNull ... params);

    MatrixProblem addErrorMessage(@NotNull @PropertyKey(resourceBundle = MatrixBundle.PATH_TO_BUNDLE) String key, Object @NotNull ... params);
}
