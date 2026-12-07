package io.matrix.ide.plugin.domain.codescan.model;

import io.matrix.model.Metadata;
import io.matrix.model.file.MdFile;
import kotlin.jvm.internal.Intrinsics;
import lombok.Data;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@Data
public class GlobalScanContext {
    private final Map<String, CodeMidMeta> indexedFqn = new LinkedHashMap<>();
    private final Map<String, CodeMidMeta> scanningFqn = new LinkedHashMap<>();
    private final Map<String, CodeMidMeta> finishedFqn = new LinkedHashMap<>();
    private final Map<String, CodeMidMeta> toDeleteFqn = new LinkedHashMap<>();
    private final Map<String, MdFile> qNameToMeta = new LinkedHashMap<>();
    private final List<ScanError> errors = new ArrayList<>();

    public Collection<MdFile> toMdFiles() {
        List<MdFile> mdFiles = new ArrayList<>();
        this.finishedFqn.forEach((k, v) -> {
            v.getAllMeta().forEach(meta -> {
                if (meta instanceof MdFile mdFile) {
                    mdFiles.add(mdFile);
                }
            });
        });
        return mdFiles;
    }

    public final void start(@NotNull CodeMidMeta codeMidMeta) {
        Intrinsics.checkNotNullParameter(codeMidMeta, "codeMidMeta");
        this.scanningFqn.put(codeMidMeta.getCodeFqn(), codeMidMeta);
    }

    public final void register(@NotNull CodeMidMeta codeMidMeta) {
        Intrinsics.checkNotNullParameter(codeMidMeta, "codeMidMeta");
        this.indexedFqn.put(codeMidMeta.getCodeFqn(), codeMidMeta);
    }

    public final void registerToDelete(@NotNull CodeMidMeta codeMidMeta) {
        Intrinsics.checkNotNullParameter(codeMidMeta, "codeMidMeta");
        this.toDeleteFqn.put(codeMidMeta.getCodeFqn(), codeMidMeta);
    }

    public final void finish(@NotNull CodeMidMeta codeMidMeta) {
        Intrinsics.checkNotNullParameter(codeMidMeta, "codeMidMeta");
        this.finishedFqn.put(codeMidMeta.getCodeFqn(), codeMidMeta);
        this.scanningFqn.remove(codeMidMeta.getCodeFqn());
    }

    public final void remove() {
        this.toDeleteFqn.forEach((k, v) -> {
            this.finishedFqn.remove(k);
        });
    }

    @Nullable
    public final MdFile bind(@Nullable Metadata meta) {
        if (!(meta instanceof MdFile file)) {
            return null;
        }
        String qname = file.validQname();
        if (qname == null) {
            return null;
        }
        return this.qNameToMeta.put(qname, file);
    }

    public final MdFile findMetaByQName(String qname) {
        if (qname == null) {
            return null;
        }
        return this.qNameToMeta.get(qname);
    }

    public final boolean isIndexed(@NotNull String codeFqn) {
        Intrinsics.checkNotNullParameter(codeFqn, "codeFqn");
        return (this.indexedFqn.get(codeFqn) != null);
    }

    public final void registerError(@NotNull ScanError scanError) {
        Intrinsics.checkNotNullParameter(scanError, "scanError");
        this.errors.add(scanError);
    }

    public void clear() {
        this.indexedFqn.clear();
        this.scanningFqn.clear();
        this.finishedFqn.clear();
        this.toDeleteFqn.clear();
        this.qNameToMeta.clear();
        this.errors.clear();
    }
}
