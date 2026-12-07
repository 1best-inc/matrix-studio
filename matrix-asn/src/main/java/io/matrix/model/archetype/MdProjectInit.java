package io.matrix.model.archetype;

import io.matrix.model.MdKind;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 项目初始化模型
 * 用于记录项目初始化信息，包括构建工具、Archetype依赖、初始化动作等
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class MdProjectInit extends MdArchetypeElement {
    // 构建工具
    private String buildTool;
    // Archetype依赖
    private Artifact artifact;
    // 初始化动作
    private String action;
    // 初始化命令行参数
    private String[] commands;

    @Override
    public MdKind getKind() {
        return MdKind.ARCH_INIT;
    }

    @Override
    public <R, A> R accept(GenericVisitor<R, A> v, A arg) {
        return v.visit(this, arg);
    }

    @Override
    public <A> void accept(VoidVisitor<A> v, A arg) {
        v.visit(this, arg);
    }

    @Data
    public static class Artifact {
        private String groupId;
        private String artifactId;
        private String version;
    }
}
