package io.matrix.ide.plugin.domain.config;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectUtil;
import io.matrix.ide.plugin.domain.project.MtProjectService;
import io.matrix.ide.plugin.idea.toolwindow.appconfig.YamlConfigService;
import io.matrix.ide.plugin.psi.PsiMetaMapper;
import io.matrix.ide.plugin.util.FilesUtil;
import io.matrix.model.StringExt;
import io.matrix.model.archetype.MdArchetype;
import io.matrix.plugin.domain.ArchPattern;
import io.matrix.plugin.domain.config.ConfigFileUtil;
import io.matrix.plugin.domain.config.ConfigManagerImpl;
import io.matrix.plugin.domain.config.model.FormalYamlFile;
import kotlin.jvm.internal.Intrinsics;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@Service(Service.Level.PROJECT)
public final class CustomConfigService extends ConfigManagerImpl {
    private static final Logger LOG = Logger.getInstance(CustomConfigService.class);
    private final Project project;
    private volatile boolean hasAutoLoaded;
    private final AssociationConfigRepo configRepo;

    public CustomConfigService(Project project) {
        this.project = project;
        this.configRepo = project.getService(AssociationConfigRepo.class);
    }

    public Project getProject() {
        return this.project;
    }

    public void setMatrixConfig(FormalYamlFile formalYamlFile) {
        if (formalYamlFile == null) {
            formalYamlFile = new FormalYamlFile();
        }
        YamlConfigService configService = project.getService(YamlConfigService.class);
        configService.validateYamlFormat(formalYamlFile);
        configService.saveConfig();
        this.matrixConfig = formalYamlFile;
    }

    public String findMatrixYamlPath() {
        List<String> paths = possibleMatrixYamlPaths();
        if (CollUtil.isEmpty(paths))
            return null;
        return FilesUtil.findFirstExistFileInProject(paths);
    }

    public String guessBasePath(@NotNull Project project) {
        Intrinsics.checkNotNullParameter(project, "project");
        ProjectUtil.guessProjectDir(project);
        return (ProjectUtil.guessProjectDir(project) != null) ? ProjectUtil.guessProjectDir(project).getPath() : null;
    }

    @Override
    public List<String> possibleMatrixYamlPaths() {
        String basePath = guessBasePath(project);
        String[] paths = new String[]{
                basePath + "/.matrix/matrix.yml",
                basePath + "/src/main/resources/matrix.yml",
                basePath + "/src/main/resources/matrix/matrix.yml",
                basePath + "/.matrix/matrix.yaml",
                basePath + "/src/main/resources/matrix.yaml",
                basePath + "/src/main/resources/matrix/matrix.yaml",
        };
        return List.of(paths);
    }

    @Override
    public FormalYamlFile loadEnterpriseConfig(String path) {
        FormalYamlFile matrixConfig = ConfigFileUtil.loadConfig(path, FormalYamlFile.class);
        setMatrixConfig(matrixConfig);
        if (matrixConfig != null) {
            ArchPattern archPattern = getArchPattern();
            loadArchetype(archPattern);
        }
        return matrixConfig;
    }

    private void loadArchetype(ArchPattern archPattern) {
        if (archPattern == null || archPattern.getArchetype() == null) {
            return;
        }
        try {
            String archContent = FilesUtil.readUtf8Str(archPattern.getArchetype());
            MdArchetype archetype = ConfigFileUtil.parseYaml(archContent, MdArchetype.class);
            archetype.setProjectRoot(getProjectRoot());
            MtProjectService projectService = project.getService(MtProjectService.class);
            projectService.setArchetype(archetype);
        } catch (Exception e) {
            LOG.error("Error parsing archetype file: " + archPattern.getArchetype(), e);
        }
    }

    @Override
    public String getProjectRoot() {
        String projectRoot = super.getProjectRoot();
        if (StrUtil.isNotBlank(projectRoot)) {
            return projectRoot;
        }
        String moduleName = PsiMetaMapper.getFirstModuleName(project);
        return StringExt.substringBeforeFirst(moduleName, "-", moduleName);
    }
}
