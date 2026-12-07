package io.matrix.ide.plugin.idea.toolwindow.appconfig;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.ColoredTreeCellRenderer;
import com.intellij.ui.SimpleTextAttributes;
import com.intellij.util.ui.tree.TreeUtil;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

public class ConfigYamlCellRender extends ColoredTreeCellRenderer {

    public ConfigYamlCellRender() {
        setOpaque(false);
    }

    public void customizeCellRenderer(@NotNull JTree tree, @Nullable Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
        Object userObject = TreeUtil.getUserObject(value);
        Intrinsics.checkNotNullParameter(tree, "tree");
        if (userObject == null) {
            return;
        }
        if (userObject instanceof String text) {
            render(text);
        } else if (userObject instanceof VirtualFile file) {
            render(file);
        }
    }

    private void render(String string) {
        setIcon(AllIcons.Actions.ModuleDirectory);
        append(string);
        append("  ");
        append(string, SimpleTextAttributes.GRAYED_ATTRIBUTES);
    }

    private void render(VirtualFile file) {
        setIcon(AllIcons.Actions.FindEntireFile);
        append(file.getName());
        append("  ");
        append(file.getPath(), SimpleTextAttributes.GRAYED_ATTRIBUTES);
    }
}
