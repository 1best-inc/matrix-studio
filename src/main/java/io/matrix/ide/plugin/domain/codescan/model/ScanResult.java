package io.matrix.ide.plugin.domain.codescan.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.intellij.psi.PsiClass;
import io.matrix.model.file.MdFile;
import io.matrix.plugin.domain.metadata.MetadataManager;
import kotlin.jvm.internal.Intrinsics;
import lombok.Data;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Data
public class ScanResult {
    private final Map<String, CodeMidMeta> resultMap;
    private final Map<String, CodeMidMeta> indexedFqn;
    private final Map<String, CodeMidMeta> scanningFqn;
    private final List<ScanError> errors;
    @JsonIgnore
    public GlobalScanContext globalScanContext;

    public ScanResult(Map<String, CodeMidMeta> resultMap, Map<String, CodeMidMeta> indexedFqn, Map<String, CodeMidMeta> scanningFqn, List<ScanError> errors) {
        this.resultMap = resultMap;
        this.indexedFqn = indexedFqn;
        this.scanningFqn = scanningFqn;
        this.errors = errors;
    }

    public final ScanResult copy(@NotNull Map<String, CodeMidMeta> resultMap, @NotNull Map<String, CodeMidMeta> indexedFqn, @NotNull Map<String, CodeMidMeta> scanningFqn, @NotNull List<ScanError> errors) {
        Intrinsics.checkNotNullParameter(resultMap, "resultMap");
        Intrinsics.checkNotNullParameter(indexedFqn, "indexedFqn");
        Intrinsics.checkNotNullParameter(scanningFqn, "scanningFqn");
        Intrinsics.checkNotNullParameter(errors, "errors");
        return new ScanResult(resultMap, indexedFqn, scanningFqn, errors);
    }

    public final List<MdFile> toMdFiles(MetadataManager metadataManager, Collection<PsiClass> psiClasses) {
        List<MdFile> mdFiles = new ArrayList<>();
        Map<String, CodeMidMeta> resultMap = getResultMap();
        psiClasses.forEach(psiClass -> {
            resultMap.get(psiClass.getQualifiedName()).getAllMeta().forEach(meta -> {
                if (meta instanceof MdFile mdFile) {
                    MdFile cachedFile = metadataManager.findByQname(mdFile.getQname(), MdFile.class);
                    mdFiles.add(mdFile);
                }
            });
        });
        return mdFiles;
    }
}
