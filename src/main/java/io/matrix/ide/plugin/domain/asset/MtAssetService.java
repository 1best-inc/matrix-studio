package io.matrix.ide.plugin.domain.asset;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.domain.common.GatewayClientService;
import io.matrix.ide.plugin.domain.config.CustomConfigService;
import io.matrix.ide.plugin.domain.project.MtProjectService;
import io.matrix.ide.plugin.util.FilesUtil;
import io.matrix.idl.writer.MdModelWriter;
import io.matrix.model.MdBlueprint;
import io.matrix.model.StringExt;
import io.matrix.model.file.MdFile;
import io.matrix.plugin.domain.asset.MtAsset;
import io.matrix.plugin.domain.config.ConfigManager;
import io.matrix.plugin.infra.asset.AssetInfraGateway;

import java.nio.file.Paths;
import java.util.List;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/9
 * @description 描述
 */
@Service(Service.Level.PROJECT)
public final class MtAssetService extends AssetInfraGateway {
    private final ConfigManager configManager;
    private final Project project;

    public MtAssetService(Project project) {
        super(project.getService(GatewayClientService.class));
        this.project = project;
        this.configManager = project.getService(CustomConfigService.class);
    }

    public MtAsset pushLocal(MdFile mdFile) {
        if (mdFile == null) {
            return null;
        }
        MtAsset asset = new MtAsset();
        asset.setOwnerCode(configManager.getProjectRoot());
        asset.setKind(mdFile.getKind().name());
        asset.setName(mdFile.getName());
        asset.setDescription(mdFile.getDescription());
        asset.setPath(mdFile.validQname());
        asset.setLang("AVDL");
        MdBlueprint blueprint = MdBlueprint.of(List.of(mdFile));
        project.getService(MtProjectService.class).injectArchetype(blueprint);
        String idl = MdModelWriter.toIdl(blueprint);
        asset.setText(idl);
        return pushAsset(asset);
    }

    public MtAsset pushLocalFile(String filePath) {
        if (StringExt.isBlank(filePath)) {
            return null;
        }
        String basePath = project.getBasePath();
        String absPath = Paths.get(filePath).isAbsolute() ? filePath : (basePath != null ? Paths.get(basePath, filePath).toString() : filePath);
        String idl = FilesUtil.readUtf8Str(absPath);
        if (StringExt.isBlank(idl)) {
            return null;
        }
        MtAsset asset = new MtAsset();
        asset.setOwnerCode(configManager.getProjectRoot());
        asset.setLang("AVDL");
        asset.setText(idl);
        String relPath = absPath;
        if (basePath != null && relPath.startsWith(basePath)) {
            relPath = relPath.substring(basePath.length());
            if (relPath.startsWith("/")) {
                relPath = relPath.substring(1);
            }
        }
        asset.setPath(relPath);
        String fileName = Paths.get(absPath).getFileName().toString();
        asset.setName(StringExt.trimEnd(fileName, ".avdl"));
        return pushAsset(asset);
    }
}
