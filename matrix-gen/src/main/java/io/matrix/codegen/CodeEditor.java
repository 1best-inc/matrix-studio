package io.matrix.codegen;

/**
 * 模板引擎接口
 */
public interface CodeEditor {

    /**
     * 全新生成代码
     */
    default String generate(GeneratedFile file) {
        return file.getContent();
    }

    /**
     * 维护代码（增量更新/重构）
     * <p>
     * 在现有代码基础上，维护代码结构的一致性，仅更新由元数据驱动的部分，
     * 同时保留用户的自定义实现。比简单的 merge 更强调对代码结构的“维护”。
     * </p>
     */
    String maintain(GeneratedFile file, CodeAccess writer);

    /**
     * 判断文件是否存在
     */
    default boolean exists(GeneratedFile file, CodeAccess writer) {
        return false;
    }
}
