package io.matrix.ide.plugin.idea.toolwindow.diff;

import com.intellij.openapi.ui.DialogWrapper;
import io.matrix.ide.plugin.MatrixBundle;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public final class DiffDialogWrapper extends DialogWrapper {
    private final JComponent panel;

    public DiffDialogWrapper(@NotNull JComponent panel) {
        super(true);
        this.panel = panel;
        this.setTitle(MatrixBundle.message("dialog.diff.name"));
        this.init();
    }

    @Override
    protected Action[] createActions() {
        return new Action[0];
    }

    @Override
    protected ActionListener createCancelAction() {
        return this::doCancelAction;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(1200, 600);
    }

    @Override
    protected @Nullable JComponent createCenterPanel() {
        return this.panel;
    }
}
