package io.matrix.ide.plugin.domain.codegen.access;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.ThrowableComputable;
import com.intellij.openapi.vfs.VfsUtil;
import com.intellij.openapi.vfs.VirtualFile;
import io.matrix.codegen.GeneratedFile;
import io.matrix.codegen.access.AccessByFileSystem;
import io.matrix.model.archetype.MdArchetype;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class AccessByIntelliJ extends AccessByFileSystem {
    public static final String HINT_PROJECT = "project";

    public AccessByIntelliJ() {
    }

    @Override
    public String getRoot(MdArchetype archetype, GeneratedFile file) {
        return "";
    }

    @Override
    public void write(GeneratedFile file, String relativePath, boolean override) throws IOException {
        Project project = file.getHint(HINT_PROJECT);
        if (project == null) {
            throw new IOException("Project base directory not found");
        }

        String content = file.getContent();
        // 获取模块根目录（相对路径）
        String moduleRoot = getRoot(file);
        // 拼接完整相对路径：模块路径/包路径/文件名
        Path relPath = Paths.get(moduleRoot, relativePath);
        
        try {
            VirtualFile baseDir = project.getBaseDir();
            if (baseDir == null) {
                throw new IOException("Project base directory not found");
            }

            // 递归查找或创建父目录
            VirtualFile currentDir = baseDir;
            for (Path part : relPath.getParent()) {
                String name = part.toString();
                VirtualFile child = currentDir.findChild(name);
                if (child == null) {
                    child = currentDir.createChildDirectory(this, name);
                }
                currentDir = child;
            }

            // 查找或创建文件
            String fileName = relPath.getFileName().toString();
            VirtualFile vf = currentDir.findChild(fileName);
            if (vf == null) {
                vf = currentDir.createChildData(this, fileName);
            } else if (!override) {
                return; // 文件存在且不覆盖
            }

            // 写入内容
            VfsUtil.saveText(vf, content);
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            if (e.getCause() instanceof IOException) {
                throw (IOException) e.getCause();
            }
            throw new IOException(e);
        }
    }

    @Override
    public String read(GeneratedFile file, String relativePath) throws IOException {
        Project project = file.getHint(HINT_PROJECT);
        if (project == null) {
            return super.read(file, relativePath);
        }

        String moduleRoot = getRoot(file.getArchetype(), file);
        Path relPath = Paths.get(moduleRoot, relativePath);

        return ApplicationManager.getApplication().runReadAction((ThrowableComputable<String, IOException>) () -> {
            VirtualFile baseDir = project.getBaseDir();
            if (baseDir == null) {
                throw new IOException("Project base directory not found");
            }

            VirtualFile vf = baseDir.findFileByRelativePath(relPath.toString());
            if (vf == null || !vf.exists()) {
                throw new IOException("File not found: " + relPath);
            }
            return VfsUtil.loadText(vf);
        });
    }

    @Override
    public boolean exists(GeneratedFile file, String relativePath) throws IOException {
        Project project = file.getHint(HINT_PROJECT);
        if (project == null) {
            throw new IOException("Project base directory not found");
        }

        String moduleRoot = getRoot(file.getArchetype(), file);
        Path relPath = Paths.get(moduleRoot, relativePath);

        return ApplicationManager.getApplication().runReadAction((ThrowableComputable<Boolean, IOException>) () -> {
            VirtualFile baseDir = project.getBaseDir();
            if (baseDir == null) {
                return false;
            }

            VirtualFile vf = baseDir.findFileByRelativePath(relPath.toString());
            return vf != null && vf.exists();
        });
    }
}
