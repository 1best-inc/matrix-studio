package io.matrix.ide.plugin.idea.toolwindow.diff;

import cn.hutool.core.collection.CollUtil;
import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.treeStructure.Tree;
import com.intellij.util.containers.SortedList;
import io.matrix.ide.plugin.MatrixIcons;
import io.matrix.ide.plugin.domain.codescan.CodeScanService;
import io.matrix.ide.plugin.domain.codescan.model.CodeMidMeta;
import io.matrix.ide.plugin.domain.codescan.model.ScanResult;
import io.matrix.ide.plugin.domain.common.MtContextService;
import io.matrix.ide.plugin.domain.metadata.MtMetadataService;
import io.matrix.model.MdKind;
import io.matrix.model.Metadata;
import io.matrix.model.file.MdFile;
import io.matrix.plugin.domain.context.PermissionKey;
import io.matrix.plugin.domain.diff.GenerateDiffUtil;
import io.matrix.plugin.domain.diff.domain.*;
import io.matrix.plugin.domain.diff.schema.GroupDiffSchema;
import io.matrix.plugin.domain.diff.schema.IDiffSchema;
import kotlin.jvm.internal.Intrinsics;
import lombok.Data;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class DiffCommon {
    private final Project project;

    public DiffCommon(Project project) {
        this.project = project;
    }

    public final void init(@NotNull JPanel myMainPanel, boolean isAll) {
        Intrinsics.checkNotNullParameter(myMainPanel, "myMainPanel");
        InvisibleTreeModel treeModel = this.initTreeNode();
        treeModel.setActivatedFilter(!isAll);
        Tree left = new Tree(treeModel);
        left.setCellRenderer(new DiffTreeCellRender(true));
        left.setLargeModel(true);
        Tree right = new Tree(treeModel);
        right.setCellRenderer(new DiffTreeCellRender(false));
        right.setLargeModel(true);
        MyExpansionListener expansionListener = new MyExpansionListener(left, right);
        TreePath rootPath = left.getPathForRow(0);
        Intrinsics.checkNotNull(rootPath);
        myMainPanel.add(this.getNorthPanel(treeModel, isAll, left, rootPath, myMainPanel), "North");
        left.addTreeExpansionListener(expansionListener);
        right.addTreeExpansionListener(expansionListener);
        left.addMouseMotionListener(new MouseListener(left, true));
        right.addMouseMotionListener(new MouseListener(right, false));
        right.setSelectionModel(left.getSelectionModel());
        JPanel panel = new JPanel(new GridLayout(1, 2));
        panel.add(left, "West");
        panel.add(right, "East");
        JBScrollPane scroll = new JBScrollPane(panel);
        scroll.getVerticalScrollBar().setUnitIncrement(30);
        myMainPanel.add(scroll, "Center");
        myMainPanel.setOpaque(false);
        myMainPanel.setPreferredSize(new Dimension(1200, 600));
        this.expandTree(left, rootPath, true);
    }

    private InvisibleTreeModel initTreeNode() {
        TreeData rootData = new TreeData("本地元数据", "平台元数据");
        InvisibleNode rootNode = new InvisibleNode(rootData, true, false);
        this.dealTreeData(this.getData(), rootNode);
        return new InvisibleTreeModel(rootNode, true);
    }

    private void dealTreeData(List<? extends IDiff> diffList, InvisibleNode parentNode) {
        if (CollUtil.isEmpty(diffList)) {
            return;
        }
        diffList.forEach(diff -> {
            boolean visible = !Intrinsics.areEqual(diff.getState(), "none");
            PluginDiffType diffType = PluginDiffType.getByCode(diff.getType());
            TreeData treeData;
            String name;
            InvisibleNode node;
            if (diff instanceof ElementGroupDiff elementGroupDiff) {
                if (diffType.isDisplay()) {
                    name = diffType.getValue();
                    treeData = new TreeData("", "");
                    if (Intrinsics.areEqual(elementGroupDiff.getState(), "created")) {
                        treeData.setRight("-");
                    } else {
                        Intrinsics.checkNotNull(name);
                        treeData.setRight(name);
                    }
                    treeData.setLeft(name + "_^_" + elementGroupDiff.getState());
                    node = new InvisibleNode(treeData, true, visible);
                    this.dealTreeData(elementGroupDiff.getChildren(), node);
                    parentNode.add(node);
                }
            } else if (diff instanceof ElementDiff elementDiff) {
                treeData = new TreeData("", "");
                name = "";
                if (Intrinsics.areEqual(elementDiff.getState(), "created")) {
                    name = "-";
                } else if (elementDiff.getCode() != null) {
                    name = elementDiff.getCode();
                    Intrinsics.checkNotNullExpressionValue(name, "getCode(...)");
                }
                treeData.setRight(name);
                name = elementDiff.getCode();
                treeData.setLeft(name + "_^_" + elementDiff.getState());
                node = new InvisibleNode(treeData, true, visible);
                this.dealTreeData(elementDiff.getChildren(), node);
                parentNode.add(node);
            } else if (diff instanceof AttributeDiff attributeDiff) {
                Intrinsics.checkNotNullExpressionValue(diffType.isDisplay, "isDisplay");
                if (diffType.isDisplay()) {
                    treeData = new TreeData("", "");
                    name = diffType.value;
                    if (Intrinsics.areEqual(attributeDiff.getState(), "created")) {
                        treeData.setRight("-");
                    } else {
                        treeData.setRight(name + "：" + attributeDiff.getBefore());
                    }
                    if (Intrinsics.areEqual(attributeDiff.getState(), "deleted")) {
                        treeData.setLeft(name + "：" + attributeDiff.getBefore() + "_^_" + attributeDiff.getState());
                    } else {
                        treeData.setLeft(name + "：" + attributeDiff.getAfter() + "_^_" + attributeDiff.getState());
                    }
                    node = new InvisibleNode(treeData, false, visible);
                    parentNode.add(node);
                }
            }
        });
    }

    private JPanel getNorthPanel(InvisibleTreeModel treeModel, boolean defaultAll, Tree tree, TreePath parent, JPanel myMainPanel) {
        JPanel jPanel = new JPanel();
        jPanel.setLayout(new FlowLayout(0));
        JButton submitButton = new JButton("提交扫描结果");
        MtContextService contextService = this.project.getService(MtContextService.class);
        submitButton.setEnabled(contextService.isHasPermission(PermissionKey.MERGE_MODEL));
        submitButton.addActionListener(this::doSubmit);
        jPanel.add(submitButton);
        JButton expandButton = new JButton("全部展开");
        expandButton.addActionListener((evt) -> this.doExpand(tree, parent));
        jPanel.add(expandButton);
        JButton collapseButton = new JButton("全部折叠");
        collapseButton.addActionListener((evt) -> this.doCollapse(tree, parent));
        jPanel.add(collapseButton);
        String allText = "展示差异数据";
        String diffText = "展示所有数据";
        JButton button = new JButton();
        button.setText(defaultAll ? allText : diffText);
        button.addActionListener(evt -> this.doAll(treeModel, button, allText, diffText, tree, parent));
        jPanel.add(button);
        JBLabel white = new JBLabel("    ");
        jPanel.add(white);

        for (int index = 1; index < 4; ++index) {
            JBLabel label = new JBLabel("");
            jPanel.add(label);
            JBLabel title;
            if (index == 1) {
                label.setIcon(MatrixIcons.Green);
                title = new JBLabel("新增数据    ");
                jPanel.add(title);
            } else if (index == 2) {
                label.setIcon(MatrixIcons.Yellow);
                title = new JBLabel("更新数据    ");
                jPanel.add(title);
            } else if (index == 3) {
                label.setIcon(MatrixIcons.Red);
                title = new JBLabel("删除数据    ");
                jPanel.add(title);
            }
        }
        return jPanel;
    }

    private void doSubmit(ActionEvent evt) {
        MtContextService contextService = this.project.getService(MtContextService.class);
        contextService.handleMetaAsync("上报本地扫描的模型内容", () -> {
            MtMetadataService metadataService = this.project.getService(MtMetadataService.class);
            metadataService.checkAndUpdateMetadataCache();
            metadataService.reportScanResult();
        });
    }

    private void doExpand(Tree tree, TreePath parent) {
        this.expandTree(tree, parent, true);
    }

    private void doCollapse(Tree tree, TreePath parent) {
        this.expandTree(tree, parent, false);
    }

    private void doAll(InvisibleTreeModel treeModel, JButton button, String allText, String diffText, Tree tree, TreePath parent) {
        if (treeModel.isActivatedFilter()) {
            treeModel.setActivatedFilter(false);
            button.setText(allText);
        } else {
            treeModel.setActivatedFilter(true);
            button.setText(diffText);
        }
        treeModel.reload();
        this.expandTree(tree, parent, true);
    }

    private List<IDiff> getData() {
        List sources = this.getSource();
        List target = this.getTarget();
        return this.generateDiff(sources, target);
    }

    private List<IDiffSchema> getSource() {
        CodeScanService scanService = this.project.getService(CodeScanService.class);
        ScanResult scanResult = scanService.getPreScanResult();
        if (null == scanResult) {
            return Collections.emptyList();
        }
        List<Metadata> metadataList = new ArrayList<>();
        for (CodeMidMeta meta : scanResult.getResultMap().values()) {
            metadataList.addAll(meta.getAllMeta());
        }
        return new ArrayList<>(classByKind(metadataList));
    }

    private List<GroupDiffSchema> classByKind(Collection<? extends Metadata> metas) {
        List<GroupDiffSchema> schemaList = new SortedList<>(new GroupDiffSchemaComparator());
        Map<MdKind, List<Metadata>> map = metas.stream()
                .filter(metadata -> metadata instanceof MdFile mdFile)
                .collect(Collectors.groupingBy(metadata -> metadata.getKind()));
        map.forEach((kind, list) -> {
            GroupDiffSchema schema = new GroupDiffSchema();
            schema.setMdKind(kind);
            schema.setMetadata(list.get(0));
            schema.setAllMetas(list);
            schemaList.add(schema);
        });
        return schemaList;
    }

    static class GroupDiffSchemaComparator implements Comparator<GroupDiffSchema> {
        @Override
        public int compare(GroupDiffSchema o1, GroupDiffSchema o2) {
            int ordinal1 = o1.getMetadata().getKind().ordinal();
            int ordinal2 = o1.getMetadata().getKind().ordinal();
            return Integer.compare(ordinal1, ordinal2);
        }
    }

    private List<IDiffSchema> getTarget() {
        MtMetadataService metadataService = this.project.getService(MtMetadataService.class);
        Map<String, MdFile> allMdFiles = metadataService.getAllMdFiles();
        return new ArrayList<>(classByKind(allMdFiles.values()));
    }

    private List<? extends IDiff> generateDiff(List<IDiffSchema> sources, List<IDiffSchema> targets) {
        List<? extends IDiff> diffList = GenerateDiffUtil.generateDiffList(sources, targets, true);
        Map<String, List> diffMap = new LinkedHashMap<>();
        for (IDiff diff : diffList) {
            List<IDiff> diffs = diffMap.computeIfAbsent(diff.getType(), k -> new ArrayList<>());
            diffs.add(diff);
        }
        List<IDiff> result = new ArrayList<>();
        for (Map.Entry<String, List> entry : diffMap.entrySet()) {
            String key = entry.getKey();
            List<IDiff> diffs = entry.getValue();
            ElementGroupDiff elementGroupDiff = new ElementGroupDiff();
            elementGroupDiff.setType(key);
            elementGroupDiff.setState(GenerateDiffUtil.generateState(diffs));
            elementGroupDiff.setChildren(diffs);
            result.add(elementGroupDiff);
        }
        return result;
    }

    private void expandTree(Tree tree, TreePath parent, boolean isOpen) {
        Object component = parent.getLastPathComponent();
        if (component instanceof TreeNode treeNode && treeNode.getChildCount() > 0) {
            if (isOpen) {
                tree.expandPath(parent);
            }

            Enumeration<? extends TreeNode> children = treeNode.children();
            Intrinsics.checkNotNullExpressionValue(children, "children(...)");
            while (children.hasMoreElements()) {
                TreeNode element = children.nextElement();
                Intrinsics.checkNotNull(element, "null cannot be cast to non-null type javax.swing.tree.TreeNode");
                TreePath path = parent.pathByAddingChild(element);
                Intrinsics.checkNotNull(path);
                this.expandTree(tree, path, isOpen);
            }
            if (!isOpen) {
                tree.collapsePath(parent);
            }
        }
    }

    public Project getProject() {
        return project;
    }

    public record MouseListener(JTree left, boolean isLeft) implements MouseMotionListener {

        @Override
        public void mouseDragged(MouseEvent e) {

        }

        @Override
        public void mouseMoved(MouseEvent e) {

        }
    }

    public record MyExpansionListener(JTree left, JTree right) implements TreeExpansionListener {
        @Override
        public void treeExpanded(TreeExpansionEvent event) {

        }

        @Override
        public void treeCollapsed(TreeExpansionEvent event) {

        }
    }

    @Data
    public static class TreeData {
        private String left;
        private String right;

        public TreeData(String left, String right) {
            this.left = left;
            this.right = right;
        }
    }
}
