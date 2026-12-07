package io.matrix.model.archetype;

import io.matrix.model.MdKind;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class MdFileType extends MdArchetypeElement {
    private MdTemplate template;
    private String type;
    private String templateRef;
    private String pkgTemplate;
    private String language = "java";

    @Override
    public MdKind getKind() {
        return MdKind.ARCH_ASSET;
    }

    @Override
    public void afterAttributesSet() {
        this.templateRef = removeAttr("templateRef");
        this.pkgTemplate = removeAttr("pkgTemplate");
    }

    public String getTypeName() {
        return type;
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
