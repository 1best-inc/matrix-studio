package io.matrix.ide.plugin.idea.toolwindow.local;

import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.SimpleToolWindowPanel;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.ui.SmartExpander;
import com.intellij.ui.TreeSpeedSearch;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.panels.VerticalBox;
import com.intellij.ui.table.JBTable;
import com.intellij.ui.treeStructure.Tree;
import com.intellij.util.EditSourceOnDoubleClickHandler;
import com.intellij.util.containers.SortedList;
import com.intellij.util.ui.StatusText;
import com.intellij.util.ui.tree.TreeUtil;
import io.matrix.ide.plugin.domain.codescan.CodeScanService;
import io.matrix.ide.plugin.domain.codescan.model.CodeMidMeta;
import io.matrix.ide.plugin.domain.codescan.model.ScanResult;
import io.matrix.ide.plugin.idea.toolwindow.MetadataComm;
import io.matrix.ide.plugin.idea.toolwindow.MetadataTreeCellRender;
import io.matrix.ide.plugin.util.ThreadUtil;
import io.matrix.model.MdKind;
import io.matrix.model.Metadata;
import io.matrix.model.file.MdFile;
import io.matrix.model.module.MdModule;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LocalModelWindow {
    @NotNull
    private final Project project;
    @NotNull
    private final ToolWindow toolWindow;
    @NotNull
    private final SimpleToolWindowPanel mainPanel;
    @NotNull
    private final ActionToolbar actionToolbar;
    @NotNull
    private final VerticalBox contentBox;
    @NotNull
    private final DefaultTreeModel metaTreeModel;
    @NotNull
    private final Tree metaTree;
    @NotNull
    private final JBScrollPane treeScrollPanel;
    @NotNull
    private final JBTable metaPropTable;
    @NotNull
    private final CodeScanService scanService;
    private volatile boolean initialized = false;

    public LocalModelWindow(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        this.project = project;
        this.toolWindow = toolWindow;
        this.mainPanel = new PanelWithData(true, "local");
        this.actionToolbar = createActionToolBar();
        this.mainPanel.setToolbar(this.actionToolbar.getComponent());
        this.contentBox = new VerticalBox();
        this.metaTreeModel = new DefaultTreeModel(new DefaultMutableTreeNode());
        this.metaTree = new Tree(this.metaTreeModel);
        initTree(this.metaTree);
        this.treeScrollPanel = new JBScrollPane(this.metaTree);
        this.metaPropTable = new JBTable();
        this.contentBox.add(this.treeScrollPanel);
        this.contentBox.add(this.metaPropTable);
        this.mainPanel.setContent(this.contentBox);
        this.scanService = project.getService(CodeScanService.class);
        this.scanService.registerPropertyChangeSupport(evt -> refreshResult());
    }

    private static class PanelWithData extends SimpleToolWindowPanel implements DataProvider {
        private final String mode;
        public PanelWithData(boolean vertical, String mode) {
            super(vertical);
            this.mode = mode;
        }
        @Override
        public Object getData(String dataId) {
            if (io.matrix.ide.plugin.idea.anaction.metadata.RefreshModelAction.MODE_KEY.getName().equals(dataId)) {
                return mode;
            }
            return null;
        }
    }

    private ActionToolbar createActionToolBar() {
        Intrinsics.checkNotNullExpressionValue(ActionManager.getInstance(), "getInstance()");
        ActionManager actionManager = ActionManager.getInstance();
        DefaultActionGroup actionGroup = new DefaultActionGroup("ACTION_GROUP", true);
        AnAction refreshAction = actionManager.getAction("RefreshModelAction");
        actionGroup.add(refreshAction);
        AnAction scanAction = actionManager.getAction("ExpAllCodeAction");
        actionGroup.add(scanAction);
        AnAction submitAction = actionManager.getAction("SubmitLocalAction");
        actionGroup.add(submitAction);
        Intrinsics.checkNotNullExpressionValue(actionManager.createActionToolbar("ACTION_TOOLBAR", actionGroup, true), "actionManager.createActi\", actionGroup, true)");
        ActionToolbar actionToolbar = actionManager.createActionToolbar("ACTION_TOOLBAR", actionGroup, true);
        actionToolbar.setTargetComponent(getComponent());
        return actionToolbar;
    }

    private void initTree(Tree tree) {
        tree.setRootVisible(false);
        tree.setShowsRootHandles(true);
        LocalModelMouseListener globalScanListener = new LocalModelMouseListener(project, tree, mainPanel);
        tree.addMouseListener(globalScanListener);
        Intrinsics.checkNotNullExpressionValue(this.metaTree.getEmptyText(), "metaTree.emptyText");
        StatusText emptyText = this.metaTree.getEmptyText();
        emptyText.appendText("暂无扫描结果").appendLine("请在完善配置后执行扫描");
        TreeUtil.installActions(tree);
        SmartExpander.installOn(tree);
        EditSourceOnDoubleClickHandler.install(tree);
        new TreeSpeedSearch(tree, this::getTreeNodeText);
    }

    private String getTreeNodeText(TreePath path) {
        Object pathComponent = path.getLastPathComponent();
        Object userObject = TreeUtil.getUserObject(pathComponent);
        if (userObject instanceof MdFile file) {
            return file.getQname() + "" + file.getCodeName();
        } else if (userObject instanceof MdModule module) {
            return module.getQname();
        } else if (userObject instanceof MdKind kind) {
            return kind.getDisplayName();
        } else if (userObject instanceof String text) {
            return text;
        }
        return null;
    }

    private void refreshResult() {
        this.metaTree.setCellRenderer(new MetadataTreeCellRender());
        this.refreshScanResult();
    }

    private void refreshScanResult() {
        ThreadUtil.runOnEDT(() -> {
            LocalModelWindow.this.getMetaTreeModel().setRoot(null);
        });

        ThreadUtil.writeOnEDTwF(() -> {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode();
            ScanResult scanResult = scanService.getPreScanResult();
            List<Metadata> metadataList = new ArrayList<>();
            for (CodeMidMeta meta : scanResult.getResultMap().values()) {
                metadataList.addAll(meta.getAllMeta());
            }
            List<DefaultMutableTreeNode> nodes = LocalModelWindow.this.renderMetaToNodes(metadataList);
            nodes.forEach(root::add);
            LocalModelWindow.this.getMetaTreeModel().setRoot(root);
            return root;
        });
    }

    private List<DefaultMutableTreeNode> renderMetaToNodes(List metaList) {
        List<DefaultMutableTreeNode> nodes = new SortedList<>(new MetadataComm.CompareByKind());
        Map<MdKind, DefaultMutableTreeNode> kindNodes = new HashMap<>();
        metaList.stream()
                .forEach(meta -> {
                    if (meta instanceof MdFile file) {
                        DefaultMutableTreeNode kindNode = kindNodes.computeIfAbsent(file.getKind(), k -> {
                            DefaultMutableTreeNode fileNode = new DefaultMutableTreeNode(k);
                            nodes.add(fileNode);
                            return fileNode;
                        });
                        DefaultMutableTreeNode metaNode = new DefaultMutableTreeNode(file);
                        kindNode.add(metaNode);
                    }
                });
        return nodes;
    }

    @NotNull
    public final Project getProject() {
        return this.project;
    }

    @NotNull
    public final ToolWindow getToolWindow() {
        return this.toolWindow;
    }

    @NotNull
    public final SimpleToolWindowPanel getMainPanel() {
        return this.mainPanel;
    }

    @NotNull
    public final ActionToolbar getActionToolbar() {
        return this.actionToolbar;
    }

    @NotNull
    public final VerticalBox getContentBox() {
        return this.contentBox;
    }

    @NotNull
    public final DefaultTreeModel getMetaTreeModel() {
        return this.metaTreeModel;
    }

    @NotNull
    public final Tree getMetaTree() {
        return this.metaTree;
    }

    @NotNull
    public final JBScrollPane getTreeScrollPanel() {
        return this.treeScrollPanel;
    }

    @NotNull
    public final JBTable getMetaPropTable() {
        return this.metaPropTable;
    }

    public final JPanel getComponent() {
        return this.mainPanel;
    }

    public void ensureLoadedOnShow() {
        if (initialized) {
            return;
        }
        ScanResult pre = this.scanService.getPreScanResult();
        boolean empty = pre == null || pre.getResultMap() == null || pre.getResultMap().isEmpty();
        if (empty) {
            this.scanService.loadLocalFromDesignDir();
        }
        this.refreshResult();
        initialized = true;
    }
}
