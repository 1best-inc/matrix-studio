package io.matrix.model.context;

import io.matrix.model.MdAnnotator;
import io.matrix.model.MdKind;
import io.matrix.model.archetype.MdArchetypeElement;
import io.matrix.model.element.MdAnnotation;
import io.matrix.model.file.MdFile;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class MdBoundedContext extends MdArchetypeElement implements MdAnnotator {
    private List<MdAnnotation> annotations;
    private String namespace;
    private List<MdFile> files = new ArrayList<>();

    @Override
    public MdKind getKind() {
        return MdKind.ARCH_BOUNDED_CONTEXT;
    }

    public <T extends MdFile> void addFile(T file) {
        files.add(file);
    }

    public static MdBoundedContext of(String name, List<MdFile> files) {
        MdBoundedContext boundedContext = new MdBoundedContext();
        boundedContext.setNamespace("");
        boundedContext.setName(name);
        boundedContext.setFiles(files);
        return boundedContext;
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