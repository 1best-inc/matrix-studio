package io.matrix.ide.plugin;

import com.intellij.ui.IconManager;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/1
 * @description 描述
 */
public class MatrixIcons {
    private static @NotNull Icon load(@NotNull String path, int cacheKey, int flags) {
        return IconManager.getInstance().loadRasterizedIcon(path, MatrixIcons.class.getClassLoader(), cacheKey, flags);
    }

    public static final @NotNull Icon Config = load("icons/config.svg", 847291365, 0);
    public static final @NotNull Icon Matrix = load("icons/matrix.svg", -623518947, 0);

    public static final @NotNull Icon Matrix_12 = load("icons/matrix_12.svg", 194726583, 0);
    public static final @NotNull Icon Matrix_16 = load("icons/matrix_16.svg", -738291456, 0);

    public static final @NotNull Icon CodeScan = load("icons/code_scan_12.svg", 563891274, 0);

    public static final @NotNull Icon MatrixClass = load("icons/config.svg", -912837465, 0);
    public static final @NotNull Icon MatrixField = load("icons/config.svg", 374819265, 0);
    public static final @NotNull Icon MatrixMethod = load("icons/config.svg", -628374195, 1);

    public static final @NotNull Icon Yellow = load("icons/yellow.svg", 937164582, 0);
    public static final @NotNull Icon Red = load("icons/red.svg", -463728195, 0);
    public static final @NotNull Icon Green = load("icons/green.svg", 182937465, 0);

    public static final @NotNull Icon MDL_12 = load("icons/matrix_12.svg", 194726583, 0);

}
