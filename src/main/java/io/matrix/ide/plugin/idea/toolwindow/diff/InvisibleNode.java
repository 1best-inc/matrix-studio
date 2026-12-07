package io.matrix.ide.plugin.idea.toolwindow.diff;

import kotlin.jvm.internal.Intrinsics;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jetbrains.annotations.Nullable;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeNode;
import java.util.Enumeration;

@Data
@EqualsAndHashCode(callSuper = true)
public class InvisibleNode extends DefaultMutableTreeNode {
    private boolean isVisible;

    public InvisibleNode(@Nullable Object userObject, boolean allowsChildren, boolean isVisible) {
        super(userObject, allowsChildren);
        this.isVisible = isVisible;
    }

    public final TreeNode getChildAt(int index, boolean filterIsActive) {
        if (!filterIsActive) {
            TreeNode childNode = super.getChildAt(index);
            Intrinsics.checkNotNullExpressionValue(childNode, "getChildAt(...)");
            return childNode;
        } else if (this.children == null) {
            throw new ArrayIndexOutOfBoundsException("node has no children");
        } else {
            int realIndex = -1;
            int visibleIndex = -1;
            Enumeration<TreeNode> enumeration = this.children.elements();
            Intrinsics.checkNotNullExpressionValue(enumeration, "elements(...)");
            TreeNode element;
            do {
                if (!enumeration.hasMoreElements()) {
                    throw new ArrayIndexOutOfBoundsException("index unmatched");
                }
                element = enumeration.nextElement();
                Intrinsics.checkNotNull(element, "null cannot be cast to non-null type InvisibleNode");
                InvisibleNode node = (InvisibleNode) element;
                if (node.isVisible) {
                    ++visibleIndex;
                }
                ++realIndex;
            } while (visibleIndex != index);

            element = this.children.elementAt(realIndex);
            Intrinsics.checkNotNull(element, "null cannot be cast to non-null type javax.swing.tree.TreeNode");
            return element;
        }
    }

    public final int getChildCount(boolean filterIsActive) {
        if (!filterIsActive) {
            return super.getChildCount();
        } else if (this.children == null) {
            return 0;
        } else {
            int count = 0;
            Enumeration<TreeNode> enumeration = this.children.elements();
            Intrinsics.checkNotNullExpressionValue(enumeration, "elements(...)");
            TreeNode element;
            while (enumeration.hasMoreElements()) {
                element = enumeration.nextElement();
                Intrinsics.checkNotNull(element, "null cannot be cast to non-null type InvisibleNode");
                InvisibleNode node = (InvisibleNode) element;
                if (node.isVisible) {
                    ++count;
                }
            }
            return count;
        }
    }
}
