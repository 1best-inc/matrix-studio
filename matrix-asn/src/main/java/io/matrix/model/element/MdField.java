package io.matrix.model.element;

import io.matrix.model.MdKind;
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
public class MdField extends MdElement {
    private Boolean inherited;
    private MdTypeInfo typeInfo;
    private Boolean required;

    @Override
    public MdKind getKind() {
        return MdKind.FIELD;
    }

    public String getType() {
        return typeInfo.getPresentableText();
    }

    public String getAvroType() {
        return typeInfo.getAvroType();
    }

    public String getGqlType() {
        return typeInfo.getGqlType();
    }

    public String getTypeSimpleName() {
        return typeInfo.getSimpleName();
    }

    public boolean isPrimitive() {
        if (typeInfo.isPrimitive()) {
            return false;
        }
        return typeInfo.isPrimitive();
    }

    public Boolean isRequired() {
        return required;
    }

    public void setRequired(Boolean required) {
        this.required = required;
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
