package io.matrix.ide.plugin.domain.codegen.engine;

import io.matrix.model.archetype.MdArchetype;
import io.matrix.model.archetype.MdFileType;
import io.matrix.model.file.MdFile;

public class GenerationFactory {

    public static GenerationEngine getEngine(MdArchetype archetype, MdFile file) {
        MdFileType fileType = archetype.getFileType(file.getAssetType());
        if (fileType == null) {
            return GenerationEngine.UNKNOWN;
        }
        switch (fileType.getLanguage()) {
            case "java":
                return new JavaParserEngine();
            default:
                return new PlainTextEngine();
        }
    }
}
