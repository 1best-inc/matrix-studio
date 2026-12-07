package io.matrix.ide.plugin.idea.toolwindow;

import com.intellij.icons.AllIcons;
import com.intellij.ui.ColoredTreeCellRenderer;
import com.intellij.ui.SimpleTextAttributes;
import com.intellij.util.ui.tree.TreeUtil;
import io.matrix.model.MdKind;
import io.matrix.model.MdReference;
import io.matrix.model.element.MdField;
import io.matrix.model.element.MdMethod;
import io.matrix.model.element.MdParameter;
import io.matrix.model.file.MdEnumObject;
import io.matrix.model.file.MdFile;
import io.matrix.model.module.MdModule;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

public class MetadataTreeCellRender extends ColoredTreeCellRenderer {
    private final static String[] arrayOfString = new String[]{"返回值", "编码", "描述", "关系", "multiplicity", "API", "请求", "类型", "代码来源"};

    @Override
    public void customizeCellRenderer(@NotNull JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
        Object userObject = TreeUtil.getUserObject(value);
        if (userObject == null) {
            return;
        }
        if (userObject instanceof MdModule module) {
            render(module);
        } else if (userObject instanceof MdKind kind) {
            render(kind);
        } else if (userObject instanceof MdFile file) {
            render(file);
        } else if (userObject instanceof MdField field) {
            render(field);
        } else if (userObject instanceof MdMethod method) {
            render(method);
        } else if (userObject instanceof MdParameter parameter) {
            render(parameter);
        } else if (userObject instanceof String text) {
            render(text);
        } else if (userObject instanceof MdReference reference) {
            render(reference);
        }
    }

    private void render(MdModule module) {
        setIcon(AllIcons.Actions.ModuleDirectory);
        append(nvl(module.getDisplayName(), module.getName()));
        append("  ");
        append(nvl(module.getName(), ""), SimpleTextAttributes.GRAYED_ATTRIBUTES);
    }

    private void render(MdKind mdKind) {
        setIcon(AllIcons.Nodes.Package);
        append(nvl(mdKind.getDisplayName(), mdKind.getCode()));
        append("  ");
        append(nvl(mdKind.getCode(), ""), SimpleTextAttributes.GRAYED_ATTRIBUTES);
    }

    private void render(MdFile mdFile) {
        Icon icon = AllIcons.Nodes.EmptyNode;
        switch (mdFile.getKind()) {
            case BIZ_CAPACITY_API:
            case EXTENSION_POINT:
            case MODEL_MAPPING:
            case BIZ_CAPACITY_SERVICE:
                icon = AllIcons.Nodes.Interface;
                break;
            case ENUM_OBJECT:
                icon = AllIcons.Nodes.Enum;
                break;
            case DATA_MODEL:
                icon = AllIcons.Nodes.DataSchema;
                break;
            default:
                icon = AllIcons.Nodes.Class;
                break;
        }
        if (mdFile instanceof MdEnumObject) {
            icon = AllIcons.Nodes.Enum;
        }
        setIcon(icon);
        append(nvl(mdFile.getDisplayName(), mdFile.getName()));
        this.append("  ");
        this.append(nvl(mdFile.getName(), ""), SimpleTextAttributes.GRAYED_ATTRIBUTES);
    }

    private void render(MdField mdField) {
        setIcon(AllIcons.Nodes.Field);
        append(nvl(mdField.getDisplayName(), mdField.getName()));
        append("  ");
        String typeCode = mdField.getTypeInfo() != null && mdField.getTypeInfo().getType() != null ? mdField.getTypeInfo().getType().getCode() : "";
        append(nvl(typeCode, ""), SimpleTextAttributes.GRAYED_ATTRIBUTES);
        append("  ");
        append(nvl(mdField.getName(), ""), SimpleTextAttributes.GRAYED_ATTRIBUTES);
    }

    private void render(MdMethod mdMethod) {
        setIcon(AllIcons.Nodes.Method);
        append(nvl(mdMethod.getDisplayName(), ""));
    }

    private void render(String string) {
        if (Intrinsics.areEqual(string, "参数")) {
            append("参数");
            append("  ");
            append("params", SimpleTextAttributes.GRAYED_ATTRIBUTES);
        } else if (checkString(string)) {
            append(string);
        } else if (Intrinsics.areEqual(string, "对象关系")) {
            append("对象关系");
            append("  ");
            append("relationships", SimpleTextAttributes.GRAYED_ATTRIBUTES);
        } else if (Intrinsics.areEqual(string, "扩展点")) {
            append("扩展点");
            append("  ");
            append("extensionPoints", SimpleTextAttributes.GRAYED_ATTRIBUTES);
        } else if (Intrinsics.areEqual(string, "映射来源")) {
            append(string + "  ");
            append("source", SimpleTextAttributes.GRAYED_ATTRIBUTES);
        } else if (Intrinsics.areEqual(string, "映射目标")) {
            append(string + "  ");
            append("target", SimpleTextAttributes.GRAYED_ATTRIBUTES);
        } else {
            append(string, SimpleTextAttributes.GRAYED_ATTRIBUTES);
        }
    }

    private boolean checkString(String string) {
        return false;
    }

    private void render(MdParameter mdParameter) {
        setIcon(AllIcons.Nodes.Parameter);
        append(nvl(mdParameter.getDisplayName(), mdParameter.getName()));
        append("  ");
        String typeCode = mdParameter.getTypeInfo() != null && mdParameter.getTypeInfo().getType() != null ? mdParameter.getTypeInfo().getType().getCode() : "";
        append(nvl(typeCode, ""), SimpleTextAttributes.GRAYED_ATTRIBUTES);
        append("  ");
        append(nvl(mdParameter.getName(), ""), SimpleTextAttributes.GRAYED_ATTRIBUTES);
    }

    private void render(MdReference mdReference) {
        setIcon(AllIcons.Nodes.Method);
        if (mdReference.getDisplayName() != null) {
            append(mdReference.getDisplayName());
        } else {
            append(mdReference.getName());
        }
    }

    private String nvl(String s, String fallback) {
        return s != null ? s : fallback;
    }
}
