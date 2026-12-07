package io.matrix.ide.plugin.idea.anaction.annotation;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import com.intellij.psi.*;
import com.intellij.psi.codeStyle.CodeStyleManager;
import io.matrix.ide.plugin.psi.PsiAnnotationUtil;
import io.matrix.ide.plugin.psi.PsiClassHelper;

public class TagZsmpServiceAction extends TagAnnotationAction {

    @Override
    protected TagAnnotationRunnable createRunnable(AnActionEvent evt, Project project, PsiFile[] psiFiles) {
        return new TagZsmpModelRunnable(evt, project, psiFiles);
    }

    static class TagZsmpModelRunnable extends TagAnnotationRunnable {
        private static final String ZsmpModelAnno = "com.zto.zsmp.annotation.ZsmpModel";
        private static final String ZsmpModelPropertyAnno = "com.zto.zsmp.annotation.ZsmpModelProperty";
        private static final String ZsmpAnnoText = "description = \"%s\"";

        public TagZsmpModelRunnable(AnActionEvent evt, Project project, PsiFile[] psiFiles) {
            super(evt, project, ZsmpModelAnno, psiFiles);
        }

        @Override
        public PsiModifierListOwner getTarget(PsiClass psiClass) {
            if (psiClass.isEnum() || psiClass.isInterface()) {
                return null;
            }
            return psiClass;
        }

        @Override
        public String getAnnoText(PsiModifierListOwner owner, String annotationFQN) {
            return ZsmpAnnoText;
        }

        protected void doProcessFile(PsiJavaFile javaFile, PsiClass psiClass, PsiModifierListOwner target, String annoText) {
            PsiClassHelper.addImport(project, javaFile, ZsmpModelAnno);
            PsiClassHelper.addImport(project, javaFile, ZsmpModelPropertyAnno);

            PsiAnnotationUtil.deleteAnnotation(psiClass, ZsmpModelAnno);
            PsiAnnotationUtil.createAnnotation(psiClass, toAnnoText(psiClass.getName()), ZsmpModelAnno);
            for (PsiField field : psiClass.getFields()) {
                PsiAnnotationUtil.deleteAnnotation(field, ZsmpModelPropertyAnno);
                PsiAnnotationUtil.createAnnotation(field, toAnnoText(field.getName()), ZsmpModelPropertyAnno);
            }
            CodeStyleManager.getInstance(project).reformat(psiClass);
        }

        private String toAnnoText(String targetName) {
            return String.format(ZsmpAnnoText, targetName);
        }
    }
}
