package io.matrix.ide.plugin.idea.toolwindow.diff;

import kotlin.jvm.internal.Intrinsics;
import lombok.EqualsAndHashCode;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;

@EqualsAndHashCode(callSuper = false)
public class InvisibleTreeModel extends DefaultTreeModel {
    private boolean isActivatedFilter;

    public InvisibleTreeModel(@Nullable TreeNode root, boolean asksAllowsChildren, boolean isActivatedFilter) {
        super(root, asksAllowsChildren);
        this.isActivatedFilter = isActivatedFilter;
    }

    public InvisibleTreeModel(@Nullable TreeNode root, boolean asksAllowsChildren) {
        this(root, asksAllowsChildren, false);
    }

    public Object getChild(@NotNull Object parent, int index) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        if (this.isActivatedFilter && parent instanceof InvisibleNode) {
            return ((InvisibleNode) parent).getChildAt(index, this.isActivatedFilter);
        } else {
            TreeNode childNode = ((TreeNode) parent).getChildAt(index);
            Intrinsics.checkNotNullExpressionValue(childNode, "getChildAt(...)");
            return childNode;
        }
    }

    public int getChildCount(@NotNull Object parent) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        return this.isActivatedFilter && parent instanceof InvisibleNode ? ((InvisibleNode) parent).getChildCount(this.isActivatedFilter) : ((TreeNode) parent).getChildCount();
    }

    public boolean isActivatedFilter() {
        return isActivatedFilter;
    }

    public void setActivatedFilter(boolean activatedFilter) {
        isActivatedFilter = activatedFilter;
    }

}
