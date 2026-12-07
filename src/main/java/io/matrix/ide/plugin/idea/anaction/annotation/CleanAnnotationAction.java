package io.matrix.ide.plugin.idea.anaction.annotation;

import com.intellij.ide.projectView.impl.nodes.PsiDirectoryNode;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.DataKey;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import com.intellij.psi.*;
import io.matrix.ide.plugin.MatrixClassNames;
import io.matrix.ide.plugin.idea.anaction.BaseMatrixAction;
import io.matrix.ide.plugin.psi.PsiAnnotationUtil;
import io.matrix.ide.plugin.psi.PsiClassHelper;
import org.jetbrains.annotations.NotNull;

public class CleanAnnotationAction extends BaseMatrixAction {

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        CleanAnnotationRunnable runnable = createRunnable(evt, project, getSingleFiles(evt, project));
        if (runnable != null) {
            WriteCommandAction.runWriteCommandAction(project, runnable);
        }
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        e.getPresentation().setEnabled(project != null && !DumbService.isDumb(project));
    }

    protected PsiFile[] getPackageFiles(AnActionEvent evt, Project project) {
        Object[] selectedItems = evt.getData(DataKey.create("selectedItems"));
        if (null == selectedItems || selectedItems.length == 0) {
            return null;
        }
        if (selectedItems[0] instanceof PsiDirectoryNode node) {
            PsiDirectory psiDirectory = node.getValue();
            return psiDirectory.getFiles();
        }
        return null;
    }

    protected PsiFile[] getSingleFiles(AnActionEvent evt, Project project) {
        PsiFile psiFile = null;
        Editor editor = evt.getData(CommonDataKeys.EDITOR);
        if (editor == null) {
            psiFile = evt.getData(CommonDataKeys.PSI_FILE);
        } else {
            psiFile = PsiDocumentManager.getInstance(project).getPsiFile(editor.getDocument());
        }
        return new PsiFile[]{psiFile};
    }

    public ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.EDT;
    }

    protected CleanAnnotationRunnable createRunnable(AnActionEvent evt, Project project, PsiFile[] psiFiles) {
        return new CleanAnnotationRunnable(evt, project, psiFiles);
    }

    public static class CleanAnnotationRunnable implements Runnable {
        protected final AnActionEvent evt;
        protected final Project project;
        protected final PsiFile[] psiFiles;

        public CleanAnnotationRunnable(AnActionEvent evt, Project project, PsiFile[] psiFiles) {
            this.evt = evt;
            this.project = project;
            this.psiFiles = psiFiles;
        }

        public PsiModifierListOwner getTarget(PsiClass psiClass) {
            if (psiClass.isEnum() || psiClass.isInterface()) {
                return null;
            }
            if (!PsiAnnotationUtil.isAnnotatedWith(psiClass, MatrixClassNames.DOMAIN_CLASSES)) {
                return null;
            }
            return psiClass;
        }

        @Override
        public void run() {
            if (psiFiles == null) {
                return;
            }
            for (PsiFile psiFile : psiFiles) {
                processFile(psiFile);
            }
        }

        protected void processFile(PsiFile psiFile) {
            if (psiFile instanceof PsiJavaFile javaFile) {
                PsiClass[] classes = javaFile.getClasses();
                for (PsiClass psiClass : classes) {
                    PsiModifierListOwner target = getTarget(psiClass);
                    if (target == null) {
                        continue;
                    }
                    PsiAnnotationUtil.deleteAnnotation(target, MatrixClassNames.DOMAIN_CLASSES);
                    PsiClassHelper.deleteImport(javaFile, MatrixClassNames.DOMAIN_CLASSES);
                }
            }
        }
    }
}
