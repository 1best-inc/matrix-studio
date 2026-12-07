package io.matrix.model.archetype;

import io.matrix.model.MdKind;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashSet;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = false, of = {"module"})
public class MdLayer extends MdArchetypeElement {
    private Set<String> fileTypes = new HashSet<>();
    private String module;

    @Override
    public MdKind getKind() {
        return MdKind.ARCH_LAYER;
    }

    public void addFileType(String fileType) {
        fileTypes.add(fileType);
    }

    public void setProjectRoot(String projectRoot) {
        if (projectRoot != null && module != null) {
            this.module = String.format(module, projectRoot);
        }
    }

    @Override
    public <R, A> R accept(GenericVisitor<R, A> v, A arg) {
        return v.visit(this, arg);
    }

    @Override
    public <A> void accept(VoidVisitor<A> v, A arg) {
        v.visit(this, arg);
    }
}
