package io.matrix.model.element;

import io.matrix.model.MdTypeInfo;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class MdParameter extends MdElement {
    private MdTypeInfo typeInfo;

    public String getTypePresentableText() {
        return typeInfo.getPresentableText();
    }

    public String getTypeCanonicalText() {
        return typeInfo.getCanonicalText();
    }

    public String getTypeSimpleName() {
        return typeInfo.getSimpleName();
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
