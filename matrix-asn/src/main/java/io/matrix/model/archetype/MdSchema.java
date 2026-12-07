package io.matrix.model.archetype;

import io.matrix.model.MdKind;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class MdSchema extends MdArchetypeElement {
    private String namespace;
    private boolean isError;

    @Override
    public MdKind getKind() {
        return MdKind.ARCH_SCHEMA;
    }

    @Override
    public <R, A> R accept(GenericVisitor<R, A> v, A arg) {
        return v.visit(this, arg);
    }

    @Override
    public <A> void accept(VoidVisitor<A> v, A arg) {
        v.visit(this, arg);
    }

    public String getFullName() {
        return String.format("%s.%s", namespace, name);
    }
}
