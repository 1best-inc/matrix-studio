package io.matrix.ide.plugin.idea.toolwindow.appconfig;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import io.matrix.ide.plugin.domain.application.MtAppService;
import io.matrix.ide.plugin.domain.config.AssociationConfigRepo;
import io.matrix.ide.plugin.domain.config.CustomConfigService;
import io.matrix.ide.plugin.domain.project.MtProjectService;
import io.matrix.model.archetype.MdArchetype;
import io.matrix.plugin.domain.config.ConfigFileUtil;
import io.matrix.plugin.domain.config.model.FormalYamlFile;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

@Service({Service.Level.PROJECT})
public final class YamlConfigService {
    private final Project project;
    private final AssociationConfigRepo configRepo;
    private final MtAppService appService;
    private final MtProjectService projectService;
    private PropertyChangeSupport changeSupport;

    public YamlConfigService(Project project) {
        this.project = project;
        this.configRepo = project.getService(AssociationConfigRepo.class);
        this.appService = project.getService(MtAppService.class);
        this.projectService = project.getService(MtProjectService.class);
        this.changeSupport = new PropertyChangeSupport(this);
    }

    public void validateYamlFormat(FormalYamlFile configFile) {
        configRepo.setEnterpriseConfig(configFile);
        if (configFile == null) {
            throw new RuntimeException("matrix.yml配置文件不正确或不存在，请创建或修改");
        }
        validateFormat(configFile);
        validateContent(configFile);
    }

    private void validateFormat(FormalYamlFile configFile) {

    }

    private void validateContent(FormalYamlFile configFile) {
        try {
            // 验证架构配置文件是否存在
            String archetypePath = "design/archetype.yaml";
            // 使用项目基础路径来构建完整的文件路径
            CustomConfigService configService = project.getService(CustomConfigService.class);
            String basePath = configService.guessBasePath(project);
            
            if (basePath == null) {
                return; // 无法获取项目基础路径
            }
            // 构建完整的文件路径
            String fullArchetypePath = basePath + "/" + archetypePath;
            // 使用 VirtualFile 系统检查文件是否存在
            VirtualFile archetypeFile = LocalFileSystem.getInstance().findFileByPath(fullArchetypePath);
            if (archetypeFile == null || !archetypeFile.exists()) {
                return; // 文件不存在
            }
            // 读取文件内容
            String archContent = new String(archetypeFile.contentsToByteArray(), "utf8");
            MdArchetype archetype = ConfigFileUtil.parseYaml(archContent, MdArchetype.class);
            
            archetype.setProjectRoot(configService.getProjectRoot());
            MtProjectService projectService = project.getService(MtProjectService.class);
            projectService.setArchetype(archetype);
            
        } catch (Exception e) {
            throw new RuntimeException("架构范式配置错误: " + e.getMessage());
        }
    }

    public void saveConfig() {
        try {
            CustomConfigService configService = project.getService(CustomConfigService.class);
            FormalYamlFile formalYamlFile = configService.getMatrixConfig();
            // TODO: implement this method

        } catch(Exception ex) {

        }
    }

    public Project getProject() {
        return this.project;
    }

    public PropertyChangeSupport getChangeSupport() {
        return this.changeSupport;
    }

    public void registerPropertyChangeSupport(PropertyChangeListener listener) {
        this.changeSupport.addPropertyChangeListener(listener);
    }

    public void change() {
        this.changeSupport.firePropertyChange("mdFileMap", null, null);
    }
}
