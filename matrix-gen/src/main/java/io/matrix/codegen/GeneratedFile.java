package io.matrix.codegen;

import io.matrix.model.archetype.MdArchetype;
import io.matrix.model.archetype.MdFileType;
import io.matrix.model.file.MdFile;
import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
@Builder
public class GeneratedFile {
    private GenerateContext ctx;
    private MdFile file;
    private String content;
    private String path;
    private MdFileType fileType;
    private String fileName;
    private Set<String> imports;

    public MdArchetype getArchetype() {
    	return ctx.getArchetype();
    }

    public String getLanguage() {
    	return fileType.getLanguage();
    }

    public <T> T getHint(String key) {
    	return ctx.getHint(key);
    }
}
