package io.matrix.ide.plugin.domain.config;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import io.matrix.plugin.domain.application.MtApp;
import io.matrix.plugin.domain.config.model.FormalYamlFile;
import io.matrix.plugin.domain.project.MtProject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@State(name = "AssociationConfig", storages = {@Storage(".matrix/MatrixProjectState.xml")})
@Service({Service.Level.PROJECT})
public final class AssociationConfigRepo implements PersistentStateComponent<AssociationConfig> {
    private final Project project;
    private volatile AssociationConfig state;

    public AssociationConfigRepo(Project project) {
        this.project = project;
        this.state = new AssociationConfig();
    }

    public MtProject getProject() {
        return this.state.getProject();
    }

    public void setProject(@NotNull MtProject value) {
        MtProject pre = this.state.getProject();
        this.state.setProject(value);
    }

    public MtApp getApp() {
        return this.state.getMtApp();
    }

    public void setApp(@NotNull MtApp value) {
        MtApp pre = this.state.getMtApp();
        this.state.setMtApp(value);
    }

    public String getServerUrl() {
        FormalYamlFile matrixConfig = getEnterpriseConfig();
        if (matrixConfig != null && matrixConfig.getMatrix() != null) {
            return matrixConfig.getMatrix().getServer();
        }
        return null;
    }

    @Override
    public @Nullable AssociationConfig getState() {
        return this.state;
    }

    @Override
    public void loadState(@NotNull AssociationConfig value) {
        this.state = value.copy();
    }

    public FormalYamlFile getEnterpriseConfig() {
        return state.getFormalYamlFile();
    }

    public void setEnterpriseConfig(FormalYamlFile configFile) {
        FormalYamlFile pre = this.state.getFormalYamlFile();
        this.state.setFormalYamlFile(configFile);
    }
}
