package io.matrix.idl.writer;

import io.matrix.model.MdBlueprint;
import io.matrix.model.archetype.MdArchetype;
import io.matrix.model.archetype.MdIdlFormat;
import io.matrix.model.file.MdFile;

import java.util.List;

public class MdModelWriter {

    public static String toIdl(MdBlueprint blueprint) {
        MdArchetype archetype = blueprint.getArchetype();
        List<MdIdlFormat.OutputItem> format = archetype.getFirstFile();
        Appendable appendable = Appendable.newAppender();
        WriteVisitor visitor = new WriteVisitor(appendable, format);
        visitor.visit(blueprint, 0);
        return appendable.toString();
    }

    private static String toIdl(MdFile mdFile) {
        Appendable appendable = Appendable.newAppender();
        WriteVisitor visitor = new WriteVisitor(appendable, null);
        visitor.visit(mdFile, 0);
        return appendable.toString();
    }
}
