package io.matrix.ide.plugin.idea.anaction.metadata;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.domain.codescan.model.ScanContext;
import io.matrix.ide.plugin.domain.metadata.MtMetadataService;
import io.matrix.ide.plugin.idea.anaction.BaseMatrixAction;
import io.matrix.ide.plugin.idea.anaction.design.ParamCollectWizard;
import io.matrix.model.file.MdFile;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SubmitLocalAction extends BaseMatrixAction {
    private static final List<String> params = new ArrayList<>();

    static {
        params.add("pageType:select:分批方式:分批提交方式:按数量分批,按类型分批,按模块分批,按领域分批");
        params.add("commitAsync:boolean:异步提交:后台异步提交:false");
        params.add("batchSize:int:单批数量:分批方式为数量分批时的单批次数量:50");
    }

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        ParamCollectWizard wizard = new ParamCollectWizard(project, "提交扫描结果", params);
        Map<String, Object> paramMap = wizard.collectParams();
        if (paramMap == null) {
            return; // 用户取消了操作
        }
        PageType pageType = PageType.of(paramMap.get("pageType").toString());
        Collection<MdFile> mdFiles = ScanContext.globalScanContext().toMdFiles();
        Map<String, List<MdFile>> batchFiles = pageType.split(mdFiles);
        MtMetadataService metadataService = project.getService(MtMetadataService.class);

        batchFiles.forEach((key, value) -> {
            metadataService.saveMetas(key, value, false);
        });
    }

    enum PageType {
        BATCH_BY_COUNT(file -> "BATCH_BY_COUNT"),
        BATCH_BY_TYPE(file -> "BATCH_BY_TYPE"),
        BATCH_BY_MODULE(file -> "BATCH_BY_MODULE"),
        BATCH_BY_DOMAIN(MdFile::getDomainCode);

        private final Function<MdFile, String> classifier;

        PageType(Function<MdFile, String> classifier) {
            this.classifier = classifier;
        }

        public Map<String, List<MdFile>> split(Collection<MdFile> mdFiles) {
            return mdFiles
                    .stream()
                    .collect(Collectors.groupingBy(classifier));
        }

        public static PageType of(String name) {
            switch (name) {
                case "按数量分批":
                    return BATCH_BY_COUNT;
                case "按类型分批":
                    return BATCH_BY_TYPE;
                case "按模块分批":
                    return BATCH_BY_MODULE;
                case "按领域分批":
                    return BATCH_BY_DOMAIN;
            }
            return BATCH_BY_COUNT;
        }
    }
}
