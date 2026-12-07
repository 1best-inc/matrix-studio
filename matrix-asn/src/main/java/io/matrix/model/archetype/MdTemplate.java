package io.matrix.model.archetype;

import io.matrix.model.MdKind;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class MdTemplate extends MdArchetypeElement {
    private String content;
    private String engine;

    @Override
    public MdKind getKind() {
        return MdKind.ARCH_TEMPLATE;
    }

    public void setContent(String content) {
        this.content = content;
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
