package io.matrix.ide.plugin.domain.codegen.chooser;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiAnnotation;
import com.intellij.psi.PsiAnnotationMemberValue;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiElement;
import com.intellij.psi.util.PsiTreeUtil;
import io.matrix.ide.plugin.MatrixClassNames;
import io.matrix.ide.plugin.psi.PsiAnnotationUtil;
import org.jetbrains.annotations.NotNull;

public class GenApplicationServiceChooser extends BaseChooser {

    @Override
    public ChooseContext preProcess(Project project, Editor editor, @NotNull PsiElement element) {
        ChooseContext context = new ChooseContext(project, editor);
        PsiClass clazz = PsiTreeUtil.getParentOfType(element, PsiClass.class);
        if (clazz != null) {
            context.setTargetElement(clazz);
            context.setAvailable(isCommandOrQueryObject(clazz));
        }
        return context;
    }

    private boolean isCommandOrQueryObject(PsiClass clazz) {
        PsiAnnotation annotation = PsiAnnotationUtil.findAnnotation(clazz, MatrixClassNames.COMMAND_OBJECT);
        if (annotation == null) {
            return false;
        }
        PsiAnnotationMemberValue assetType = annotation.findAttributeValue("assetType");
        if (assetType == null) {
            return false;
        }
        return assetType.getText().contains("COMMAND") || assetType.getText().contains("QUERY");
    }
}
