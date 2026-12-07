package io.matrix.model.visitor;

import io.matrix.model.MdBlueprint;
import io.matrix.model.Metadata;
import io.matrix.model.archetype.*;
import io.matrix.model.context.ContextRelation;
import io.matrix.model.context.MdBoundedContext;
import io.matrix.model.context.MdContextMap;
import io.matrix.model.element.*;
import io.matrix.model.file.MdFile;
import io.matrix.model.module.MdModule;

public interface VoidVisitor<A> {
    default void defaultAction(Metadata node, A arg) {
    }

    default void visit(MdBlueprint node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdArchetype node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdBoundedContext node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdContextMap node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdAction node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdFileType node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdSchema node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdTemplate node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdLayer node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdFile node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdMethod node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdField node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdInput node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdOutput node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdModule node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdParameter node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdConstraint node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(ContextRelation node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdAnnotation node, A arg) {
        defaultAction(node, arg);
    }

    default void visit(MdProjectInit node, A arg) {
        defaultAction(node, arg);
    }
}
