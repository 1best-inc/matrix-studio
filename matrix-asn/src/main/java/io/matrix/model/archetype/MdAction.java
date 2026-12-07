package io.matrix.model.archetype;

import io.matrix.model.MdKind;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class MdAction extends MdArchetypeElement {
    private String templateRef;
    private String target;
    private String actionType;
    private List<String> collectors;

    @Override
    public MdKind getKind() {
        return MdKind.ARCH_ACTION;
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
