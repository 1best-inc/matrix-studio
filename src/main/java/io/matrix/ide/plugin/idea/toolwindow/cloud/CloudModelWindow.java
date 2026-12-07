package io.matrix.ide.plugin.idea.toolwindow.cloud;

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
import io.matrix.ide.plugin.domain.metadata.MtMetadataCaches;
import io.matrix.ide.plugin.idea.toolwindow.MetadataComm;
import io.matrix.ide.plugin.idea.toolwindow.MetadataTreeCellRender;
import io.matrix.ide.plugin.util.ThreadUtil;
import io.matrix.model.MdKind;
import io.matrix.model.file.MdFile;
import io.matrix.model.module.MdModule;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CloudModelWindow {
    private final Project project;
    private final ToolWindow toolWindow;
    private final SimpleToolWindowPanel mainPanel;
    private final ActionToolbar actionToolbar;
    private final VerticalBox contentBox;
    private final DefaultTreeModel metaTreeModel;
    private final Tree metaTree;
    private final JBScrollPane treeScrollPanel;
    private final JBTable metaPropTable;
    private final MtMetadataCaches metadataCaches;
    private volatile boolean initialized = false;

    public CloudModelWindow(Project project, ToolWindow toolWindow) {
        this.project = project;
        this.toolWindow = toolWindow;
        this.mainPanel = new PanelWithData(true, "cloud");
        this.actionToolbar = createActionToolBar();
        this.mainPanel.setToolbar(this.actionToolbar.getComponent());
        this.contentBox = new VerticalBox();
        this.metaTreeModel = new DefaultTreeModel(new DefaultMutableTreeNode());
        this.metaTree = new Tree(this.metaTreeModel);
        this.initTree(this.metaTree);
        this.treeScrollPanel = new JBScrollPane(this.metaTree);
        this.metaPropTable = new JBTable();
        this.contentBox.add(this.treeScrollPanel);
        this.contentBox.add(this.metaPropTable);
        this.mainPanel.setContent(this.contentBox);
        this.metaTree.setCellRenderer(new MetadataTreeCellRender());
        this.metadataCaches = project.getService(MtMetadataCaches.class);
        this.metadataCaches.registerPropertyChangeSupport(evt -> refreshMetadataCacheResult());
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
        DefaultActionGroup actionGroup = new DefaultActionGroup("ACTION_GROUP", false);
        AnAction refreshAction = ActionManager.getInstance().getAction("RefreshModelAction");
        actionGroup.add(refreshAction);
        AnAction syncAction = ActionManager.getInstance().getAction("PullModelAction");
        actionGroup.add(syncAction);
        AnAction genAction = ActionManager.getInstance().getAction("GenerateCodeAction");
        actionGroup.add(genAction);
        Intrinsics.checkNotNullExpressionValue(actionManager.createActionToolbar("ACTION_TOOLBAR", (ActionGroup)actionGroup, true), "actionManager.createActi\", actionGroup, true)");
        ActionToolbar toolbar = actionManager.createActionToolbar("ACTION_TOOLBAR", actionGroup, true);
        toolbar.setTargetComponent(getComponent());
        return toolbar;
    }

    private void initTree(Tree tree) {
        CloudModelMouseListener listener = new CloudModelMouseListener(this.project, tree, this.mainPanel);
        tree.addMouseListener(listener);
        tree.setRootVisible(false);
        tree.setShowsRootHandles(true);
        Intrinsics.checkNotNullExpressionValue(this.metaTree.getEmptyText(), "metaTree.emptyText");
        StatusText emptyText = this.metaTree.getEmptyText();
        emptyText.appendText("暂无扫描结果").appendLine("请在完善配置后执行扫描");
        TreeUtil.installActions(tree);
        SmartExpander.installOn(tree);
        EditSourceOnDoubleClickHandler.install(tree, null);
        new TreeSpeedSearch(tree, this::getTreeNodeText);
    }

    private String getTreeNodeText(TreePath path) {
        Object pathComponent = path.getLastPathComponent();
        Object userObject = TreeUtil.getUserObject(pathComponent);
        if (userObject instanceof MdFile file) {
            return file.getQname() + "" + file.getCodeName();
        } else if (userObject instanceof MdModule module) {
            return module.getQname();
        } else if(userObject instanceof MdKind kind) {
            return kind.getCode();
        }else if (userObject instanceof String text) {
            return text;
        }
        return null;
    }

    private void refreshMetadataCacheResult() {
        ThreadUtil.runOnEDT(() -> {
            CloudModelWindow.this.getMetaTreeModel().setRoot(null);
        });

        ThreadUtil.writeOnEDTwF(() -> {
            DefaultMutableTreeNode root = new DefaultMutableTreeNode();
            createNodes().forEach(root::add);
            CloudModelWindow.this.getMetaTreeModel().setRoot(root);
            return root;
        });
    }

    private List<DefaultMutableTreeNode> createNodes() {
        List<DefaultMutableTreeNode> nodes = new SortedList<>(new MetadataComm.CompareByKind());
        MtMetadataCaches metadataCaches = this.metadataCaches;
        if (metadataCaches == null) {
            return nodes;
        }
        Map<String, MdFile> allMdFiles = metadataCaches.getCloudFiles();
        if (allMdFiles == null) {
            return nodes;
        }
        Map<MdKind, DefaultMutableTreeNode> kindNodes = new HashMap<>();
        for (MdFile file : allMdFiles.values()) {
            DefaultMutableTreeNode kindNode = kindNodes.computeIfAbsent(file.getKind(), k -> {
                DefaultMutableTreeNode fileNode = new DefaultMutableTreeNode(k);
                nodes.add(fileNode);
                return fileNode;
            });
            DefaultMutableTreeNode metaNode = new DefaultMutableTreeNode(file);
            kindNode.add(metaNode);
        }
        return nodes;
    }

    public final JPanel getComponent() {
        return this.mainPanel;
    }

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

    public void ensureLoadedOnShow() {
        if (initialized) {
            return;
        }
        if (this.metadataCaches.getCloudFiles() == null || this.metadataCaches.getCloudFiles().isEmpty()) {
            this.metadataCaches.loadCloudFromDesignDir();
        }
        this.refreshMetadataCacheResult();
        initialized = true;
    }
}
