package io.matrix.model.frontend;

import io.matrix.model.MdExtInfo;
import io.matrix.model.MetaContext;
import io.matrix.model.Metadata;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public abstract class MdFrontendElement implements Metadata {
    protected String name;
    protected String displayName;
    protected String description;
    protected MdExtInfo ext;

    @Override
    public String getCodeName() {
        return name;
    }

    @Override
    public String getGlobalId() {
        return null;
    }

    @Override
    public void updateContext(MetaContext context) {
    }

    @Override
    public <R, A> R accept(GenericVisitor<R, A> v, A arg) {
        return v.defaultAction(this, arg);
    }

    @Override
    public <A> void accept(VoidVisitor<A> v, A arg) {
        v.defaultAction(this, arg);
    }
}
