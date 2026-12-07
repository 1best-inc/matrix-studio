package io.matrix.ide.plugin.domain.config;

import io.matrix.plugin.domain.application.MtApp;
import io.matrix.plugin.domain.config.model.FormalYamlFile;
import io.matrix.plugin.domain.project.MtProject;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AssociationConfig {
    private FormalYamlFile formalYamlFile;
    private MtProject project;
    private MtApp mtApp;

    public AssociationConfig(FormalYamlFile formalYamlFile, MtProject project, MtApp mtApp) {
        this.formalYamlFile = formalYamlFile;
        this.project = project;
        this.mtApp = mtApp;
    }

    public AssociationConfig copy(){
        return new AssociationConfig(formalYamlFile, project, mtApp);
    }
}
