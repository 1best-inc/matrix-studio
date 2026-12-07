package io.matrix.model.filter;

import io.matrix.model.MdBlueprint;
import io.matrix.model.MdKind;
import io.matrix.model.MdKindGroup;
import io.matrix.model.Metadata;
import io.matrix.model.archetype.MdArchetype;
import io.matrix.model.context.MdBoundedContext;
import io.matrix.model.element.MdField;
import io.matrix.model.element.MdMethod;
import io.matrix.model.file.MdFile;
import io.matrix.model.visitor.GenericVisitor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

public class FilterVisitor implements GenericVisitor<Boolean, FilterContext> {
    private final ElementFilter<FilterContext> filter;
    private List<Metadata> result = new ArrayList<>();

    public FilterVisitor(ElementFilter<FilterContext> filter) {
        this.filter = filter;
    }

    @Override
    public Boolean visit(MdBlueprint node, FilterContext ctx) {
        MdKind mdKind = ctx.getKind();
        if (null != mdKind && mdKind.getGroup() == MdKindGroup.ARCHETYPE) {
            Supplier<Collection<? extends Metadata>> getChildren = () -> Arrays.asList(node.getArchetype());
            return visitInner(node, ctx, getChildren);
        }
        if (mdKind == MdKind.BLUEPRINT) {
            return visitInner(node, ctx, null);
        } else {
            return visitInner(node, ctx, node::getBoundedContexts);
        }
    }

    @Override
    public Boolean visit(MdArchetype node, FilterContext ctx) {
        MdKind mdKind = ctx.getKind();
        switch (mdKind) {
            case ARCH_ASSET:
                return visitInner(node, ctx, node::getAllFileTypes);
            case ARCH_LAYER:
                return visitInner(node, ctx, node::getAllLayers);
            case ARCH_ACTION:
                return visitInner(node, ctx, node::getAllActions);
            case ARCH_TEMPLATE:
                return visitInner(node, ctx, node::getAllTemplates);
            default:
                return visitInner(node, ctx, null);
        }
    }

    @Override
    public Boolean visit(MdBoundedContext node, FilterContext ctx) {
        return visitInner(node, ctx, node::getFiles);
    }

    @Override
    public Boolean visit(MdFile node, FilterContext ctx) {
        MdKind mdKind = ctx.getKind();
        if (mdKind == MdKind.FIELD) {
            return visitInner(node, ctx, node::getFields);
        }
        if (mdKind == MdKind.METHOD) {
            return visitInner(node, ctx, node::getMethods);
        }
        return visitInner(node, ctx, null);
    }

    @Override
    public Boolean visit(MdMethod node, FilterContext ctx) {
        return visitInner(node, ctx, null);
    }

    @Override
    public Boolean visit(MdField node, FilterContext ctx) {
        return visitInner(node, ctx, null);
    }

    private Boolean visitInner(Metadata node, FilterContext ctx, Supplier<Collection<? extends Metadata>> getChildren) {
        ctx.set(node);
        if (filter.test(ctx)) {
            result.add(node);
            return true;
        }

        if (ctx.getKind() != node.getKind() && getChildren != null) {
            for (Metadata child : getChildren.get()) {
                Boolean isMatch = child.accept(this, ctx);
                if (isMatch && ctx.isFindFirst()) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<Metadata> getResult() {
        return result;
    }

    public <T extends Metadata> T getFirst() {
        return result.isEmpty() ? null : (T) result.get(0);
    }
}
