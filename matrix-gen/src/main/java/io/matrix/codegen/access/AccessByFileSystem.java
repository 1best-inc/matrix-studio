package io.matrix.codegen.access;

import io.matrix.codegen.CodeAccess;
import io.matrix.codegen.GenerateContext;
import io.matrix.codegen.GeneratedFile;
import io.matrix.model.archetype.MdArchetype;
import io.matrix.model.file.MdFile;
import io.matrix.model.module.MdModule;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * 访问器：本地文件系统
 */
public class AccessByFileSystem extends CodeAccess {
    private static final String HINT_OUTPUT_DIR = "outputDir";

    @Override
    public String getRoot(MdArchetype archetype, GeneratedFile file) {
        return file.getHint(HINT_OUTPUT_DIR);
    }

    protected Path getFilePath(GeneratedFile file, String relativePath) {
        return Paths.get(getRoot(file), relativePath);
    }

    @Override
    public void write(GeneratedFile file, String relativePath, boolean override) throws IOException {
        Path filePath = getFilePath(file, relativePath);
        // 确保父目录存在
        File parent = filePath.toFile().getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs()) {
                // double check if it was created concurrently
                if (!parent.exists()) {
                    throw new IOException("Failed to create parent directories for: " + filePath);
                }
            }
        }

        // 写入文件内容
        Files.write(filePath, file.getContent().getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    @Override
    public String read(GeneratedFile file, String relativePath) throws IOException {
        Path filePath = getFilePath(file, relativePath);
        if (!Files.exists(filePath)) {
            throw new IOException("File not found: " + filePath);
        }
        return new String(Files.readAllBytes(filePath), StandardCharsets.UTF_8);
    }

    @Override
    public boolean exists(GeneratedFile file, String relativePath) throws IOException {
        Path filePath = getFilePath(file, relativePath);
        return Files.exists(filePath);
    }

    @Override
    public String getPath(MdArchetype archetype, GeneratedFile file) {
        MdFile mdFile = file.getFile();
        String assetType = mdFile.getAssetType();
        String language = archetype.getFileLanguage(assetType);
        if (language == null) {
            language = "java";
        }

        // 1. Determine Module Directory
        MdModule module = archetype.getModule4File(mdFile);
        String moduleName = module != null ? module.getName() : "";
        if (moduleName == null) {
            moduleName = "";
        }

        // 2. Determine Source Directory and Extension
        String sourceDir;
        String extension;
        switch (language.toUpperCase()) {
            case "JAVA":
                sourceDir = "src/main/java";
                extension = ".java";
                break;
            case "KOTLIN":
                sourceDir = "src/main/kotlin";
                extension = ".kt";
                break;
            case "GROOVY":
                sourceDir = "src/main/groovy";
                extension = ".groovy";
                break;
            case "GRAPHQL":
                sourceDir = "src/main/resources";
                extension = ".graphqls";
                break;
            default:
                sourceDir = "src/main/resources";
                extension = "";
                break;
        }

        // 3. Determine Package/Directory Path
        String basePackage = file.getHint(GenerateContext.HINT_BASE_PACKAGE);
        String pkg = archetype.buildFilePackage(basePackage, assetType);
        String pkgPath = pkg != null ? pkg.replace(".", File.separator) : "";

        // 4. Determine File Name
        String fileName = file.getFileName();
        if (fileName == null || fileName.isEmpty()) {
            fileName = mdFile.getCodeName() == null ? mdFile.getName() : mdFile.getCodeName();
            fileName += extension;
        }

        // 5. Construct Full Relative Path
        return Paths.get(moduleName, sourceDir, pkgPath, fileName).toString();
    }
}
