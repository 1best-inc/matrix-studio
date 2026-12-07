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

public interface GenericVisitor<R, A> {

    default R defaultAction(Metadata node, A arg) {
        return null;
    }

    default R visit(MdBlueprint blueprint, A arg) {
        return defaultAction(blueprint, arg);
    }

    default R visit(MdArchetype node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdSchema node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdBoundedContext node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdContextMap node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdAction node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdFileType node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdTemplate node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdConstraint node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdLayer node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdFile node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdMethod node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdField node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdInput node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdOutput node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdDataField node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdEventHandler node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdParameter node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdScheduler node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdModule node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(ContextRelation node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdAnnotation node, A arg) {
        return defaultAction(node, arg);
    }

    default R visit(MdProjectInit node, A arg) {
        return defaultAction(node, arg);
    }
}