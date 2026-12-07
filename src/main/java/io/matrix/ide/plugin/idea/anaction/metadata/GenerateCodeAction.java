package io.matrix.ide.plugin.idea.anaction.metadata;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.domain.codegen.CodeGenerateService;
import io.matrix.ide.plugin.domain.metadata.MtMetadataCaches;
import io.matrix.ide.plugin.idea.anaction.BaseMatrixAction;
import io.matrix.ide.plugin.util.PluginUtil;
import io.matrix.model.file.MdFile;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Map;

public class GenerateCodeAction extends BaseMatrixAction {

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        MtMetadataCaches caches = project.getService(MtMetadataCaches.class);
        Map<String, MdFile> mdFileMap = caches.getCloudFiles();
        if (mdFileMap.isEmpty()) {
            PluginUtil.show("云端目录中未找到模型文件", "生成代码");
            return;
        }
        Collection<MdFile> mdFiles = mdFileMap.values();
        CodeGenerateService codeGenService = project.getService(CodeGenerateService.class);
        codeGenService.generate(mdFiles);
    }
}
