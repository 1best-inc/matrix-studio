package io.matrix.ide.plugin.domain.codegen;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDirectory;
import io.matrix.ide.plugin.domain.config.CustomConfigService;
import io.matrix.ide.plugin.domain.project.MtProjectService;
import io.matrix.ide.plugin.psi.PsiClassHelper;
import io.matrix.ide.plugin.template.BuildInGenerateInfo;
import io.matrix.ide.plugin.template.CustomGenerateInfo;
import io.matrix.ide.plugin.template.GenerateInfoBase;
import io.matrix.ide.plugin.util.MtLibraryUtil;
import io.matrix.model.MdKind;
import io.matrix.model.file.MdFile;
import io.matrix.plugin.domain.ArchPattern;
import io.matrix.plugin.domain.codegen.CodeTemplateManagerImpl;
import io.matrix.plugin.domain.config.ConfigManager;

@Service({Service.Level.PROJECT})
public final class CodeTemplateService extends CodeTemplateManagerImpl {
    private final ConfigManager configManager;
    private final Project project;

    public CodeTemplateService(Project project) {
        this.configManager = project.getService(CustomConfigService.class);
        this.project = project;
    }

    @Override
    protected String getDalLibrarySuffix(ArchPattern pattern) {
        return MtLibraryUtil.hasMpLibrary(project) ? "MP" : "TK";
    }

    @Override
    protected boolean isSupport(ArchPattern pattern, MdKind kind) {
        if (null == pattern || null == kind) {
            return false;
        }
        switch (pattern.getBase()) {
            case DDD_ONION:
                break;
            default:
                return false;
        }
        switch (kind) {
            case BIZ_CAPACITY_SERVICE:
            case DOMAIN_SERVICE:
            case DOMAIN_OBJECT:
            case APPLICATION_SERVICE:
            case STRUCTURE_OBJECT:
            case CUSTOM_OBJECT:
            case DOMAIN_EVENT:
            case DOMAIN_EVENT_CONSUMER:
            case MODEL_MAPPING:
            case DATA_MODEL:
            case EXTENSION_POINT:
            case FIELD:
            case METHOD:
            case COMPILE_UNIT:
                break;
            default:
                return false;
        }
        return true;
    }

    @Override
    public String getTemplateText(MdKind kind, MdFile mdFile) {
        MtProjectService projectService = project.getService(MtProjectService.class);
        return projectService.getTemplateText(mdFile);
    }

    public GenerateInfoBase<MdFile> getGenerateInfo(Project project, MdFile mdFile) {
        ArchPattern archPattern = this.configManager.getArchPattern();
        return getGenerateInfo(project, archPattern, mdFile,  false);
    }

    public GenerateInfoBase<MdFile> getGenerateInfo(Project project, MdFile mdFile, boolean isResource) {
        ArchPattern archPattern = this.configManager.getArchPattern();
        return getGenerateInfo(project, archPattern, mdFile,  isResource);
    }

    public GenerateInfoBase<MdFile> getGenerateInfo(Project project, ArchPattern pattern, MdFile mdFile, boolean isResource) {
        String templateText = getTemplateText(mdFile.getKind(), mdFile);
        String moduleName = mdFile.getModule().getName();
        PsiDirectory dir = null;
        if (isResource) {
            dir = PsiClassHelper.findResourceDir(project, moduleName, mdFile.getNamespace());
        } else {
            dir = PsiClassHelper.findDirectoryBy(project, moduleName, mdFile.getNamespace());
        }
        if (null != templateText) {
            return new CustomGenerateInfo<>(project, mdFile, dir, templateText);
        }
        String templateName = getTemplateName(pattern, mdFile.getKind(), mdFile);
        return new BuildInGenerateInfo(project, mdFile, dir, templateName);
    }
}
