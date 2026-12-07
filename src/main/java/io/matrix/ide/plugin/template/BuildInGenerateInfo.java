package io.matrix.ide.plugin.template;

import com.intellij.ide.fileTemplates.FileTemplate;
import com.intellij.ide.fileTemplates.FileTemplateManager;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDirectory;
import io.matrix.model.Metadata;

public class BuildInGenerateInfo<M extends Metadata> extends GenerateInfoBase<M> {
    protected String templateName;

    public BuildInGenerateInfo(Project project, M metadata, PsiDirectory dir, String templateName) {
        super(project, metadata, dir);
        this.templateName = templateName;
    }

    public FileTemplate getTemplate() {
        return getTemplateByName(project, templateName);
    }

    @Override
    public String getTemplateText() {
        FileTemplate template = getTemplate();
        if (template == null) {
            return null;
        }
        return template.getText();
    }

    @Override
    protected void init(M metadata) {

    }

    public static FileTemplate getTemplateByName(Project project, String templateName) {
        return FileTemplateManager.getInstance(project).getInternalTemplate(templateName);
    }
}
