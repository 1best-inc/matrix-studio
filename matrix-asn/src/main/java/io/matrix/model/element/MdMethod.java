package io.matrix.model.element;

import io.matrix.model.MdKind;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class MdMethod extends MdElement {
    private Boolean inherited;
    private List<MdInput> inputs;
    private MdOutput output;

    @Override
    public MdKind getKind() {
        return MdKind.METHOD;
    }

    public String getReturnType() {
        if (output == null || output.getTypeInfo() == null) {
            return "void";
        }
        return output.getTypePresentableText();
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
