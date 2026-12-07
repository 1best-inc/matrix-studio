package io.matrix.ide.plugin.idea.toolwindow.appconfig;

import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.OnePixelDivider;
import com.intellij.openapi.ui.SimpleToolWindowPanel;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.ui.OnePixelSplitter;
import com.intellij.ui.ScrollPaneFactory;
import com.intellij.ui.SideBorder;
import com.intellij.ui.SmartExpander;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.panels.VerticalBox;
import com.intellij.ui.treeStructure.Tree;
import com.intellij.util.EditSourceOnDoubleClickHandler;
import com.intellij.util.ui.StatusText;
import com.intellij.util.ui.tree.TreeUtil;
import io.matrix.ide.plugin.util.ThreadUtil;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.beans.PropertyChangeEvent;

public class ConfigWindow {
    private final Project project;
    private final ToolWindow toolWindow;
    private final SimpleToolWindowPanel mainPanel;
    private final ActionToolbar actionToolbar;
    private final VerticalBox contentBox;
    private final DefaultTreeModel metaTreeModel;
    private final Tree metaTree;
    private final JBScrollPane treeScrollPanel;
    private final JTextArea completeText;
    private final JTextArea simpleText;

    public ConfigWindow(@NotNull Project project, @Nullable ToolWindow toolWindow) {
        this.project = project;
        this.toolWindow = toolWindow;
        this.completeText = new JTextArea();
        this.simpleText = new JTextArea();
        this.actionToolbar = createActionToolBar();
        this.mainPanel = new SimpleToolWindowPanel(true);
        this.mainPanel.setToolbar(this.actionToolbar.getComponent());
        this.contentBox = new VerticalBox();
        this.metaTreeModel = new DefaultTreeModel(new DefaultMutableTreeNode());
        this.metaTree = new Tree(this.metaTreeModel);
        initTree(this.metaTree);
        this.treeScrollPanel = new JBScrollPane(this.metaTree);
        this.contentBox.add(this.metaTree);
        JPanel textPanel = new JPanel(new BorderLayout());
        this.simpleText.setEditable(false);
        this.simpleText.setText("Matrix 相关配置文件");
        textPanel.add(this.simpleText);
        textPanel.setBackground(new Color(60, 63, 65, 255));
        OnePixelSplitter op = new OnePixelSplitter(false);
        op.setFirstComponent(ScrollPaneFactory.createScrollPane(this.contentBox));
        op.setSecondComponent(ScrollPaneFactory.createScrollPane(textPanel));
        this.mainPanel.add(op);
        this.mainPanel.setBorder(new SideBorder(OnePixelDivider.BACKGROUND, 8));
        this.metaTree.setCellRenderer(new ConfigYamlCellRender());
        YamlConfigService configService = project.getService(YamlConfigService.class);
        configService.registerPropertyChangeSupport((PropertyChangeEvent evt) -> {
            this.refreshResult();
        });
        refreshResult();
    }

    private void initTree(Tree tree) {
        tree.setRootVisible(false);
        tree.setShowsRootHandles(true);
        ConfigMouseListener globalScanListener = new ConfigMouseListener(tree, this.project, this.simpleText, this.completeText);
        tree.addMouseListener(globalScanListener);
        Intrinsics.checkNotNullExpressionValue(this.metaTree.getEmptyText(), "getEmptyText(...)");
        StatusText emptyText = this.metaTree.getEmptyText();
        emptyText.appendText("暂无扫描结果").appendLine("请先完善配置后执行扫描");
        TreeUtil.installActions(tree);
        SmartExpander.installOn(tree);
        EditSourceOnDoubleClickHandler.install(tree);
    }

    private ActionToolbar createActionToolBar() {
        Intrinsics.checkNotNullExpressionValue(ActionManager.getInstance(), "getInstance(...)");
        ActionManager actionManager = ActionManager.getInstance();
        DefaultActionGroup actionGroup = new DefaultActionGroup("ACTION_GROUP", true);
        AnAction scanAction = ActionManager.getInstance().getAction("ScanConfigYamlAction");
        actionGroup.add(scanAction);
        Intrinsics.checkNotNullExpressionValue(actionManager.createActionToolbar("ACTION_TOOLBAR", (ActionGroup) actionGroup, true), "createActionToolbar(...)");
        ActionToolbar toolbar = actionManager.createActionToolbar("ACTION_TOOLBAR", (ActionGroup) actionGroup, true);
        toolbar.setTargetComponent(getComponent());
        return toolbar;
    }

    private void refreshResult() {
        this.simpleText.setText("");
        this.completeText.setText("");
        ThreadUtil.invokeLater(() -> ConfigWindow.this.metaTreeModel.setRoot(null));
    }

    public final Project getProject() {
        return this.project;
    }

    public final ToolWindow getToolWindow() {
        return this.toolWindow;
    }

    public final JPanel getComponent() {
        return this.mainPanel;
    }
}
