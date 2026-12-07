package io.matrix.ide.plugin.idea.anaction.annotation;

import cn.hutool.core.util.StrUtil;
import com.intellij.ide.projectView.impl.nodes.PsiDirectoryNode;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.DataKey;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.*;
import com.intellij.psi.codeStyle.CodeStyleManager;
import io.matrix.ide.plugin.MatrixClassNames;
import io.matrix.ide.plugin.idea.anaction.BaseMatrixAction;
import io.matrix.ide.plugin.psi.PsiAnnotationUtil;
import io.matrix.ide.plugin.psi.PsiClassHelper;
import org.jetbrains.annotations.NotNull;

public abstract class TagAnnotationAction extends BaseMatrixAction {

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        TagAnnotationRunnable runnable = createRunnable(evt, project, getSingleFiles(evt, project));
        if (runnable != null) {
            WriteCommandAction.runWriteCommandAction(project, runnable);
        }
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

    protected abstract TagAnnotationRunnable createRunnable(AnActionEvent evt, Project project, PsiFile[] psiFiles);

    public static abstract class TagAnnotationRunnable implements Runnable {
        protected final AnActionEvent evt;
        protected final Project project;
        protected final String annotationFQN;
        protected final PsiFile[] psiFiles;

        public TagAnnotationRunnable(AnActionEvent evt, Project project, String annotationFQN, PsiFile[] psiFiles) {
            this.annotationFQN = annotationFQN;
            this.evt = evt;
            this.project = project;
            this.psiFiles = psiFiles;
        }

        public PsiModifierListOwner getTarget(PsiClass psiClass) {
            if (psiClass.isEnum() || psiClass.isInterface()) {
                return null;
            }
            if (PsiAnnotationUtil.isAnnotatedWith(psiClass, MatrixClassNames.DOMAIN_CLASSES)) {
                return null;
            }
            return psiClass;
        }

        public abstract String getAnnoText(PsiModifierListOwner owner, String annotationFQN);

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
                    String annoText = getAnnoText(target, annotationFQN);
                    if (StrUtil.isNotBlank(annoText)) {
                        doProcessFile(javaFile, psiClass, target, annoText);
                    }
                }
            }
        }

        protected void doProcessFile(PsiJavaFile javaFile, PsiClass psiClass, PsiModifierListOwner target, String annoText) {
            PsiClassHelper.addImport(project, javaFile, annotationFQN);
            PsiAnnotationUtil.deleteAnnotation(target, annotationFQN);
            PsiAnnotationUtil.createAnnotation(target, annoText, annotationFQN);
            CodeStyleManager.getInstance(project).reformat(psiClass);
        }
    }
}
