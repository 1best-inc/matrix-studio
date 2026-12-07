package io.matrix.ide.plugin.domain.metadata;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.domain.codescan.CodeScanService;
import io.matrix.ide.plugin.domain.codescan.model.CodeMidMeta;
import io.matrix.ide.plugin.domain.codescan.model.ScanResult;
import io.matrix.ide.plugin.domain.config.CustomConfigService;
import io.matrix.ide.plugin.domain.user.MtUserService;
import io.matrix.model.file.MdFile;
import io.matrix.plugin.domain.metadata.MetadataManagerImpl;
import io.matrix.plugin.domain.util.CopierUtil;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/9
 * @description 描述
 */
@Service(Service.Level.PROJECT)
public final class MtMetadataService extends MetadataManagerImpl {
    private final Project project;
    private final CodeScanService scanService;

    public MtMetadataService(Project project) {
        super(project.getService(CustomConfigService.class),
                project.getService(MtUserService.class),
                project.getService(MtMetadataCaches.class));
        this.project = project;
        this.scanService = project.getService(CodeScanService.class);
    }

    public <T extends MdFile> T getMutableMeta(@NotNull String qname, @NotNull Class clazz, boolean forceFetch) {
        MdFile meta = findByQname(qname, clazz);
        return (T) CopierUtil.clone(meta);
    }

    public void checkAndUpdateMetadataCache() {
        updateMetadataCache();
    }

    public Map<String, MdFile> getAllMdFiles() {
        return metadataCaches.getAllMdFiles();
    }

    private MdFile fetchNewAndUpdateLocal(MdFile mdFile) {
        Intrinsics.checkNotNullParameter(mdFile, "mdFile");
        MdFile platformMeta = null;
        if (platformMeta == null) {
            this.metadataCaches.remove(mdFile);
        } else {
            this.metadataCaches.replace(platformMeta);
        }
        return platformMeta;
    }

    public List<MdFile> saveMetas(String commitId, List<MdFile> mdFiles, boolean isDelete) {
        Set<String> qnames = new HashSet<>();
        Map<String, MdFile> allMdFiles = new LinkedHashMap<>(getAllMdFiles());
        List<MdFile> result = new ArrayList<>();
        for (MdFile mdFile : mdFiles) {
            String qname = mdFile.getQname();
            if (qnames.contains(qname)) {
                continue;
            }
            result.add(mdFile);
            qnames.add(qname);
        }
        if (isDelete) {
            mdFiles.forEach(v -> {
                //noinspection UseBulkOperation
                result.add(v);
            });
        }
        this.reportResult(commitId, result);
        return result;
    }

    private void reportResult(String commitId, final List<MdFile> files) {
        String projectCode = configManager.getProjectCode();
        String appCode = configManager.getAppCode();

//        Pair pair = metadataGateway.reportResult(projectCode, appCode, commitId, files);
//        if (pair == null) {
//            AppUiUtil.runBackgroundTask(project, "上报模型", () -> {
//                updateMetadataCache();
//            });
//        } else {
//            CompletableFuture completableFuture = (CompletableFuture) pair.getKey();
//            completableFuture.thenAccept((status) -> {
//
//            });
//        }
    }

    public boolean reportScanResult() {
        ScanResult scanResult = scanService.getPreScanResult();
        if (scanResult == null) {
            return false;
        }
        List<MdFile> mdFiles = new ArrayList<>();
        Map<String, CodeMidMeta> resultMap = scanResult.getResultMap();
        resultMap.forEach((k, v) -> {
            v.getAllMeta().forEach(meta -> {
                if (meta instanceof MdFile mdFile) {
                    // TODO
                    MdFile cachedFile = this.metadataCaches.findByQname(mdFile.getQname(), MdFile.class);
                    mdFiles.add(mdFile);
                }
            });
        });
        if (mdFiles.isEmpty()) {
            return false;
        }
        this.updateMetadataCache();
        return true;
    }
}
