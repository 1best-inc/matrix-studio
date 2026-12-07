package io.matrix.ide.plugin.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.resource.ClassPathResource;
import cn.hutool.core.io.resource.FileResource;
import cn.hutool.core.io.resource.NoResourceException;
import cn.hutool.core.io.resource.Resource;
import cn.hutool.core.util.StrUtil;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public final class FilesUtil {

    public static String readUtf8Str(String resource) {
        Intrinsics.checkNotNullParameter(resource, "resource");
        Intrinsics.checkNotNullExpressionValue(getResourceObj(resource).readUtf8Str(), "readUtf8Str(...)");
        return getResourceObj(resource).readUtf8Str();
    }

    public static void writeUtf8(String content, String dir, String... fileNames) {
        Intrinsics.checkNotNullParameter(dir, "dir");
        Intrinsics.checkNotNullParameter(fileNames, "fileName");
        try {
            Path path = Path.of(dir, fileNames);
            if (!Files.exists(path))
                Files.createDirectories(path.getParent());
            Files.writeString(path, content, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Failed to write file", e);
        }
    }

    public static Resource getResourceObj(String path) {
        Intrinsics.checkNotNullParameter(path, "path");
        if (StrUtil.isNotBlank(path) && FileUtil.isAbsolutePath(path))
            return new FileResource(path);
        return new ClassPathResource(path, FilesUtil.class.getClassLoader());
    }

    public static InputStream getStreamSafe(@NotNull String resource) {
        Intrinsics.checkNotNullParameter(resource, "resource");
        try {
            return getResourceObj(resource).getStream();
        } catch (NoResourceException noResourceException) {
            return null;
        }
    }

    public static String readStr(@NotNull String resource, @NotNull Charset charset) {
        Intrinsics.checkNotNullParameter(resource, "resource");
        Intrinsics.checkNotNullParameter(charset, "charset");
        Intrinsics.checkNotNullExpressionValue(getResourceObj(resource).readStr(charset), "readStr(...)");
        return getResourceObj(resource).readStr(charset);
    }

    public static Resource getResourceObjSafe(@NotNull String path) {
        Resource resource;
        Intrinsics.checkNotNullParameter(path, "path");
        try {
            resource = getResourceObj(path);
            Resource resource1 = resource, it = resource1;
            resource = FileUtil.exist(path) ? resource1 : null;
        } catch (NoResourceException ex) {
            resource = null;
        }
        return resource;
    }

    @NotNull
    public static String guessDevProjectDir() {
        Intrinsics.checkNotNull(FilesUtil.class.getClassLoader().getResource(""));
        Intrinsics.checkNotNullExpressionValue(FilesUtil.class.getClassLoader().getResource("").getPath(), "getPath(...)");
        String classPath = FilesUtil.class.getClassLoader().getResource("").getPath();
        String[] arrayOfString = new String[2];
        arrayOfString[0] = "common/build";
        arrayOfString[1] = "plugin/build";
        int index = Arrays.stream(arrayOfString).mapToInt(classPath::indexOf).filter(it -> it >= 0).findFirst().orElse(-1);
        if (index < 0)
            return classPath;
        Intrinsics.checkNotNullExpressionValue(classPath.substring(0, index), "substring(...)");
        return classPath.substring(0, index);
    }

    public static void copyResourcesFromJar(@NotNull String jarFilePath, @NotNull String resourcePath, @NotNull String destinationDir) {
        Intrinsics.checkNotNullParameter(jarFilePath, "jarFilePath");
        Intrinsics.checkNotNullParameter(resourcePath, "resourcePath");
        Intrinsics.checkNotNullParameter(destinationDir, "destinationDir");

        try {
            FileUtil.mkdir(destinationDir);
            Resource jarResource = new FileResource(jarFilePath);
            try (InputStream inputStream = jarResource.getStream()) {
                if (inputStream != null) {
                    FileUtil.writeFromStream(inputStream, destinationDir + "/" + resourcePath);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to copy resources from jar", e);
        }
    }

    public static String findFirstExistFileInProject(@NotNull List<String> paths) {
        Intrinsics.checkNotNullParameter(paths, "paths");
        return paths.stream().filter(FileUtil::exist).findFirst().orElse(null);
    }
}
