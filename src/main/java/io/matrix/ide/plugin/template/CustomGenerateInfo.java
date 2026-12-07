package io.matrix.ide.plugin.template;

import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDirectory;
import io.matrix.model.Metadata;

public class CustomGenerateInfo<M extends Metadata> extends GenerateInfoBase<M> {
    private final String templateContent;

    public CustomGenerateInfo(Project project, M metadata, String templateContent) {
        this(project, metadata, null, templateContent);
    }

    public CustomGenerateInfo(Project project, M metadata, PsiDirectory directory, String templateContent) {
        super(project, metadata, directory);
        this.templateContent = templateContent;
        this.isReformat = true;
    }

    @Override
    public String getTemplateText() {
        return templateContent;
    }

    @Override
    protected void init(M metadata) {

    }
}
