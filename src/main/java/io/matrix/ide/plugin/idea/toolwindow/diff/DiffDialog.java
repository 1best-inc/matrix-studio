package io.matrix.ide.plugin.idea.toolwindow.diff;

public final class DiffDialog {
    private static DiffDialogWrapper dialog;

    public static void setDialog(DiffDialogWrapper dialog) {
        DiffDialog.dialog = dialog;
    }

    public static DiffDialogWrapper getDialog() {
        return dialog;
    }
}
