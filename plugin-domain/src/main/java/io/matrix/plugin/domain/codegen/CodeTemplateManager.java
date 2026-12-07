package io.matrix.plugin.domain.codegen;

import io.matrix.plugin.domain.ArchPattern;
import io.matrix.model.MdKind;
import io.matrix.model.file.MdFile;

public interface CodeTemplateManager {

    String getTemplateName(ArchPattern pattern, MdKind kind, MdFile mdFile);

    default String getTemplateName(String patternCode, MdKind kind, MdFile mdFile) {
        return getTemplateName(ArchPattern.of(patternCode), kind, mdFile);
    }

    String getTemplateText(MdKind kind, MdFile mdFile);

    default String getTemplateText(String patternCode, MdKind kind, MdFile mdFile) {
        return getTemplateText(kind, mdFile);
    }
}
