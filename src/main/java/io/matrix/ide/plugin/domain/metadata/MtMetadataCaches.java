package io.matrix.ide.plugin.domain.metadata;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import io.matrix.idl.parser.MdModelParser;
import io.matrix.idl.parser.MdParseListener;
import io.matrix.model.MdBlueprint;
import io.matrix.model.context.MdBoundedContext;
import io.matrix.model.file.MdFile;
import io.matrix.plugin.domain.metadata.cache.MetadataCaches;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/2
 * @description 描述
 */
@Service({Service.Level.PROJECT})
public final class MtMetadataCaches extends MetadataCaches {
    @NotNull
    private final Project project;
    private final Map<String, MdFile> cloudFilesMap = new ConcurrentHashMap<>();

    public MtMetadataCaches(@NotNull Project project) {
        Intrinsics.checkNotNullParameter(project, "project");
        this.project = project;
    }

    @NotNull
    public final Project getProject() {
        return this.project;
    }

    public Map<String, MdFile> getCloudFiles() {
        return cloudFilesMap;
    }

    public void replaceAllCloud(Collection<MdFile> files) {
        cloudFilesMap.clear();
        if (files != null) {
            for (MdFile meta : files) {
                if (meta != null) {
                    cloudFilesMap.put(meta.getQname(), meta);
                }
            }
        }
        notifyChange();
    }

    public void loadCloudFromDesignDir() {
        String basePath = project.getBasePath();
        if (basePath == null) {
            return;
        }
        Path cloudDir = Path.of(basePath, "design", "cloud");
        if (!Files.exists(cloudDir)) {
            replaceAllCloud(null);
            return;
        }
        List<String> filePaths;
        try {
            filePaths = Files.list(cloudDir)
                    .filter(p -> Files.isRegularFile(p))
                    .filter(p -> p.getFileName().toString().endsWith(".avdl"))
                    .map(Path::toString)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            replaceAllCloud(null);
            return;
        }
        if (filePaths.isEmpty()) {
            replaceAllCloud(null);
            return;
        }
        MdModelParser parser = new MdModelParser();
        MdBlueprint blueprint = parser.parseFiles(filePaths, MdParseListener.of());
        List<MdFile> files = new ArrayList<>();
        if (blueprint != null && blueprint.getBoundedContexts() != null) {
            for (MdBoundedContext ctx : blueprint.getBoundedContexts()) {
                if (ctx != null && ctx.getFiles() != null) {
                    files.addAll(ctx.getFiles());
                }
            }
        }
        replaceAllCloud(files);
    }
}
