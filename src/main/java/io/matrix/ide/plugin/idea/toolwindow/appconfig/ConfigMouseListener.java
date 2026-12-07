package io.matrix.ide.plugin.idea.toolwindow.appconfig;

import com.intellij.openapi.project.Project;
import com.intellij.ui.treeStructure.Tree;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class ConfigMouseListener implements MouseListener {
    private Tree tree;
    private Project project;
    private final JTextArea simpleText;
    private final JTextArea completeText;

    private long lastClickTime;

    public ConfigMouseListener(@NotNull Tree tree, @NotNull Project project, @NotNull JTextArea simpleText, @NotNull JTextArea completeText) {
        this.tree = tree;
        this.project = project;
        this.simpleText = simpleText;
        this.completeText = completeText;
    }

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {

    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }
}
