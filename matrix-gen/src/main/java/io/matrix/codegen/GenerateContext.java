package io.matrix.codegen;

import io.matrix.codegen.helper.GenerateHelper;
import io.matrix.model.MdBlueprint;
import io.matrix.model.Metadata;
import io.matrix.model.archetype.MdAction;
import io.matrix.model.archetype.MdArchetype;
import io.matrix.model.archetype.MdFileType;
import io.matrix.model.archetype.MdTemplate;
import io.matrix.model.file.MdFile;
import lombok.Builder;
import lombok.Data;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
public final class GenerateContext {
    public static final String HINT_BASE_PACKAGE = "basePackage";

    @Builder.Default
    private Map<String, Object> hintMap = new HashMap<>();
    private String generateAction;
    private MdBlueprint blueprint;
    private final List<GeneratedFile> result;
    private List<List<Runnable>> steps;
    private Map<String, Object> paramMap;

    public Collection<MdFile> getAllFiles() {
        return blueprint.getAllFiles();
    }

    public MdArchetype getArchetype() {
        return blueprint.getArchetype();
    }

    public void addFile(GeneratedFile file) {
        result.add(file);
    }

    public List<? extends Metadata> allAggregates() {
        return GenerateHelper.allAggregates(blueprint);
    }

    public MdAction getGenerateAction() {
        MdArchetype archetype = getArchetype();
        if (generateAction == null && archetype.getProjectInit() != null) {
            generateAction = archetype.getProjectInit().getAction();
        }
        return archetype.getAction(generateAction);
    }

    public int getGeneratedCount() {
        return result == null ? 0 : result.size();
    }

    public MdTemplate getTemplate(MdAction action) {
        return getArchetype().getTemplate(action.getTemplateRef());
    }

    public String getTemplate(String templateName) {
        MdTemplate template = getArchetype().getTemplate(templateName);
        if (template == null) {
            return null;
        }
        return template.getContent();
    }

    public MdBlueprint getBlueprint() {
        return blueprint;
    }

    public String getBasePackage() {
        return getHint(HINT_BASE_PACKAGE);
    }

    public void putHint(String key, Object value) {
        hintMap.put(key, value);
    }

    public <T> T getHint(String key) {
        return (T) hintMap.get(key);
    }

    public MdFileType getFileType(MdFile file) {
        return getArchetype().getFileType(file);
    }

    public void resetBasePackage() {
        if (null == blueprint) {
            return;
        }
        blueprint.resetBasePackage(getBasePackage());
    }
}
