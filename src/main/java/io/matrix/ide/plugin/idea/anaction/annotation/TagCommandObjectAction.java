package io.matrix.ide.plugin.idea.anaction.annotation;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiJavaFile;
import com.intellij.psi.PsiModifierListOwner;
import io.matrix.ide.plugin.MatrixClassNames;
import io.matrix.model.StringExt;

public class TagCommandObjectAction extends TagAnnotationAction {

    @Override
    protected TagAnnotationRunnable createRunnable(AnActionEvent evt, Project project, PsiFile[] psiFiles) {
        return new TagDomainEventRunnable(evt, project, psiFiles);
    }

    static class TagDomainEventRunnable extends TagAnnotationRunnable {
        public TagDomainEventRunnable(AnActionEvent evt, Project project, PsiFile[] psiFiles) {
            super(evt, project, MatrixClassNames.DOMAIN_EVENT, psiFiles);
        }

        @Override
        public String getAnnoText(PsiModifierListOwner owner, String annotationFQN) {
            if (owner instanceof PsiClass psiClass) {
                String className = psiClass.getName();
                String domain = StringExt.guessSecondWord4Camel(className);
                return String.format("domain=\"%s\", type=\"COMMAND\", name=\"%s\", desc=\"%s\"", domain, className, className);
            }
            return null;
        }

        @Override
        protected void doProcessFile(PsiJavaFile javaFile, PsiClass psiClass, PsiModifierListOwner target, String annoText) {
            super.doProcessFile(javaFile, psiClass, target, annoText);
        }
    }
}
