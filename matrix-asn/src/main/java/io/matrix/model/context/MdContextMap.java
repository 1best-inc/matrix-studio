package io.matrix.model.context;

import io.matrix.model.MdKind;
import io.matrix.model.archetype.MdArchetypeElement;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class MdContextMap extends MdArchetypeElement {
    private List<BoundedContext> boundedContexts;
    private List<ContextRelation> relations;
    @Override
    public MdKind getKind() {
        return MdKind.ARCH_CONTEXT_MAP;
    }

    public void addBoundedContext(BoundedContext boundedContext) {
        if (boundedContexts == null) {
            boundedContexts = new java.util.ArrayList<>();
        }
        boundedContexts.add(boundedContext);
    }

    public void addRelation(ContextRelation relation) {
        if (relations == null) {
            relations = new java.util.ArrayList<>();
        }
        relations.add(relation);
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
