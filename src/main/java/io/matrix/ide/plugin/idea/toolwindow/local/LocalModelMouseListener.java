package io.matrix.ide.plugin.idea.toolwindow.local;

import cn.hutool.core.collection.CollUtil;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.SimpleToolWindowPanel;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.openapi.ui.popup.ListPopup;
import com.intellij.openapi.ui.popup.ListPopupStep;
import com.intellij.openapi.ui.popup.PopupStep;
import com.intellij.openapi.ui.popup.util.BaseListPopupStep;
import com.intellij.psi.PsiClass;
import com.intellij.ui.treeStructure.Tree;
import com.intellij.util.OpenSourceUtil;
import com.intellij.util.ui.components.BorderLayoutPanel;
import io.matrix.ide.plugin.MatrixBundle;
import io.matrix.ide.plugin.domain.common.MtContextService;
import io.matrix.ide.plugin.idea.toolwindow.diff.DiffCommon;
import io.matrix.ide.plugin.idea.toolwindow.diff.DiffDialog;
import io.matrix.ide.plugin.idea.toolwindow.diff.DiffDialogWrapper;
import io.matrix.ide.plugin.psi.PsiClassHelper;
import io.matrix.ide.plugin.util.PluginUtil;
import io.matrix.ide.plugin.util.ThreadUtil;
import io.matrix.model.file.MdFile;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LocalModelMouseListener implements MouseListener {
    private final Project project;
    private final Tree tree;
    private final SimpleToolWindowPanel mainPanel;

    public LocalModelMouseListener(Project project, Tree tree, SimpleToolWindowPanel mainPanel) {
        this.project = project;
        this.tree = tree;
        this.mainPanel = mainPanel;
    }

    @Override
    public void mouseClicked(MouseEvent evt) {
        if (MouseEvent.BUTTON3 != evt.getButton()) {
            return;
        }
        List<MdFile> mdFiles = new ArrayList<>();
        DefaultMutableTreeNode[] nodes = getTree().getSelectedNodes(DefaultMutableTreeNode.class, null);
        Arrays.stream(nodes).forEach(node -> {
            if (node.getUserObject() instanceof MdFile mdFile) {
                mdFiles.add(mdFile);
            }
        });
        MtContextService contextService = project.getService(MtContextService.class);
        List<MenuAction> menus = new ArrayList<>();
        if (CollUtil.isNotEmpty(mdFiles)) {
            Arrays.stream(MenuAction.values()).forEach(menus::add);
        }
        if (CollUtil.isEmpty(menus)) {
            return;
        }
        ListPopupStep listPopupStep = new BaseListPopupStep<MenuAction>("", menus) {

            public PopupStep onChosen(MenuAction selectedValue, boolean finalChoice) {
                Intrinsics.checkNotNullParameter(selectedValue, "selectedValue");
                this.doFinalStep(() -> stepTask(selectedValue, finalChoice, mdFiles));
                return super.onChosen(selectedValue, finalChoice);
            }

            private void stepTask(MenuAction selectedValue, boolean finalChoice, List<MdFile> mdFiles) {
                if (!finalChoice || CollUtil.isEmpty(mdFiles)) {
                    return;
                }
                MdFile mdFile = mdFiles.get(0);
                switch (selectedValue) {
                    case NAVIGATE_TO:
                        doNavigateTo(mdFile, project);
                        break;
                    case REMOVE_ANNO:
                        doRemoveAnno(mdFile, project);
                        break;
                    case LOOKUP_DIFF:
                        doLookupDiff(mdFile, project);
                        break;
                }
            }

            public @NotNull String getTextFor(MenuAction value) {
                return value.getTitle();
            }
        };
        ListPopup listPopup = JBPopupFactory.getInstance().createListPopup(listPopupStep);
        listPopup.showInScreenCoordinates(evt.getComponent(), evt.getLocationOnScreen());
    }

    private void doNavigateTo(MdFile mdFile, Project project) {
        PsiClass psiClass = PsiClassHelper.findClassBy(project, mdFile);
        if (null == psiClass || !psiClass.isValid()) {
            PluginUtil.show("当前模型对应的 Fqn 缺失，无法打开文件", MatrixBundle.message("name"));
            return;
        }
        OpenSourceUtil.navigate(true, psiClass);
    }

    private void doRemoveAnno(MdFile mdFile, Project project) {
        PsiClass psiClass = PsiClassHelper.findClassBy(project, mdFile);
        if (null == psiClass || !psiClass.isValid()) {
            PluginUtil.show("当前模型对应的 Fqn 缺失，找到对应文件", MatrixBundle.message("name"));
            return;
        }
        ThreadUtil.runOnEDT(() -> PsiClassHelper.cleanAnnotation(psiClass, mdFile));
    }

    private void doLookupDiff(MdFile mdFile, Project project) {
        JPanel jPanel = new BorderLayoutPanel();
        new DiffCommon(project).init(jPanel, false);
        DiffDialogWrapper wrapper = new DiffDialogWrapper(jPanel);
        DiffDialog.setDialog(wrapper);
        DiffDialogWrapper dialog = DiffDialog.getDialog();
        Intrinsics.checkNotNull(dialog);
        dialog.pack();
        dialog = DiffDialog.getDialog();
        Intrinsics.checkNotNull(dialog);
        dialog.show();
    }

    enum MenuAction {
        NAVIGATE_TO("打开代码文件"),
        REMOVE_ANNO("移除模型注解"),
        LOOKUP_DIFF("查看差异数据");

        private final String title;

        MenuAction(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }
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

    public Project getProject() {
        return project;
    }

    public Tree getTree() {
        return tree;
    }

    public SimpleToolWindowPanel getMainPanel() {
        return mainPanel;
    }
}
