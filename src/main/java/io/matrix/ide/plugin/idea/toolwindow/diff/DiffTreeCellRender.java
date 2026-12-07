package io.matrix.ide.plugin.idea.toolwindow.diff;

import com.intellij.ui.ColoredTreeCellRenderer;
import com.intellij.ui.SimpleTextAttributes;
import com.intellij.util.ui.tree.TreeUtil;
import io.matrix.ide.plugin.MatrixIcons;
import io.matrix.model.StringExt;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

public class DiffTreeCellRender extends ColoredTreeCellRenderer {
    @Nullable
    private final Boolean isScan;
    @Nullable
    public static final String STATE_SEPARATOR = "_^_";
    @NotNull
    public static final String MODIFIED_LABEL = "__&__";
    @NotNull
    public static final String CREATE_LABEL = "__*__";
    @NotNull
    public static final String DELETED_LABEL = "__%__";

    public DiffTreeCellRender(@Nullable Boolean isScan) {
        this.isScan = isScan;
        this.setOpaque(false);
    }

    @Override
    public void customizeCellRenderer(@NotNull JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
        Intrinsics.checkNotNullParameter(tree, "tree");
        Object userObject = TreeUtil.getUserObject(value);
        if (userObject instanceof String text) {
            this.render(text);
        } else if (userObject instanceof DiffCommon.TreeData treeData) {
            this.render(treeData);
        }
    }

    private void render(DiffCommon.TreeData treeData) {
        if (Intrinsics.areEqual(this.isScan, true)) {
            this.render(treeData.getLeft());
        } else {
            this.render(treeData.getRight());
        }
    }

    private void render(String text) {
        String value;
        if (text.contains(STATE_SEPARATOR)) {
            value = StringExt.substringBeforeFirst(text, STATE_SEPARATOR, null);
            switch (value) {
                case "modified":
                    value += "__&__⚫";
                    break;
                case "created":
                    value += "__*__⚫";
                    break;
                case "deleted":
                    value += "__%__⚫";
                    break;
            }
        } else {
            value = text;
        }
        if (!value.contains(MODIFIED_LABEL) && !value.contains(CREATE_LABEL) && !value.contains(DELETED_LABEL)) {
            this.append(dealTooLongString(value));
        } else if (value.contains("：")) {
            String first = StringExt.substringBeforeFirst(value, "：", null);
            this.append(first);
            this.append("  ");
            String last = StringExt.substringAfterLast(value, "：", null);
            this.dealRound(last);
        } else {
            this.dealRound(value);
        }
    }

    private void dealRound(String text) {
        String value;
        if(text.contains(MODIFIED_LABEL)) {
            value = StringExt.substringBeforeFirst(text, MODIFIED_LABEL, null);
            this.append(dealTooLongString(value), SimpleTextAttributes.GRAYED_ATTRIBUTES);
            this.setIcon(MatrixIcons.Yellow);
        } else if (text.contains(CREATE_LABEL)) {
            value = StringExt.substringBeforeFirst(text, CREATE_LABEL, null);
            this.append(dealTooLongString(value), SimpleTextAttributes.GRAYED_ATTRIBUTES);
            this.setIcon(MatrixIcons.Green);
        } else if (text.contains(DELETED_LABEL)) {
            value = StringExt.substringBeforeFirst(text, DELETED_LABEL, null);
            this.append(dealTooLongString(value), SimpleTextAttributes.GRAYED_ATTRIBUTES);
            this.setIcon(MatrixIcons.Red);
        } else {
            this.append(dealTooLongString(text), SimpleTextAttributes.GRAYED_ATTRIBUTES);
        }
    }

    private String dealTooLongString(String value) {
        if (value.length() > 30) {
            String text = value.substring(0, 28);
            Intrinsics.checkNotNullExpressionValue(text, "this as java.lang.String…ing(startIndex, endIndex)");
            return text + "...";
        } else {
            return value;
        }
    }
}
