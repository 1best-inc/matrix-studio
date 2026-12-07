package io.matrix.ide.plugin.idea.newproject;

import com.intellij.ide.util.projectWizard.ModuleBuilder;
import com.intellij.openapi.module.ModuleType;
import io.matrix.ide.plugin.MatrixIcons;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

public final class MatrixModuleType extends ModuleType {
    @NotNull
    private static final MatrixModuleType INSTANCE = new MatrixModuleType();
    @NotNull
    public static final String ID = "MATRIX_MODEL";
    @NotNull
    public static final String NAME = "Matrix Project";
    @NotNull
    public static final String DESCRIPTION = "Matrix Project";

    protected MatrixModuleType() {
        super(ID);
    }

    @Override
    public @NotNull ModuleBuilder createModuleBuilder() {
        return new MatrixModuleBuilder();
    }

    @Override
    public @NotNull @Nls(capitalization = Nls.Capitalization.Title) String getName() {
        return NAME;
    }

    @Override
    public @NotNull @Nls(capitalization = Nls.Capitalization.Sentence) String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public @NotNull Icon getNodeIcon(boolean isOpened) {
        return MatrixIcons.Matrix_16;
    }
}
