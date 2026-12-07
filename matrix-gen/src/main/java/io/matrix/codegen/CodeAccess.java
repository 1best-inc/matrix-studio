package io.matrix.codegen;

import io.matrix.model.archetype.MdArchetype;

import java.io.IOException;

/**
 * 输出写入器接口
 * <p>
 * 抽象文件输出操作，隔离底层文件系统差异。
 * 支持：
 * 1. 本地文件系统（CLI/Maven使用）
 * 2. IDEA VirtualFileSystem（插件使用）
 * </p>
 */
public abstract class CodeAccess {
    public static final String EXTENSION_KEY = "EXT_" + CodeAccess.class.getName();

    /**
     * 获取根目录
     *
     * @param archetype 架构
     * @param file      文件
     * @return 根目录
     */
    public abstract String getRoot(MdArchetype archetype, GeneratedFile file);

    /**
     * 获取根目录
     *
     * @param file 文件
     * @return 根目录
     */
    protected String getRoot(GeneratedFile file) {
        return getRoot(file.getArchetype(), file);
    }

    /**
     * 写入文本内容
     *
     * @param file         文件
     * @param override     是否覆盖已存在文件
     * @throws IOException IO异常
     */
    public abstract void write(GeneratedFile file, String relativePath, boolean override) throws IOException;

    /**
     * 读取文本内容
     *
     * @param relativePath 相对输出目录的路径
     * @return 文件内容
     * @throws IOException IO异常
     */
    public abstract String read(GeneratedFile file, String relativePath) throws IOException;

    /**
     * 判断文件是否存在
     *
     * @param relativePath 相对输出目录的路径
     * @return 文件是否存在
     * @throws IOException IO异常
     */
    public abstract boolean exists(GeneratedFile file, String relativePath) throws IOException;

    /**
     * 获取文件路径
     *
     * @param archetype 架构
     * @param file      文件
     * @return 文件路径
     */
    public abstract String getPath(MdArchetype archetype, GeneratedFile file);
}
