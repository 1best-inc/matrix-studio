package io.matrix.plugin.domain.codegen;

import io.matrix.codegen.GenerateContext;
import io.matrix.model.MdBlueprint;
import io.matrix.model.file.MdFile;

import java.util.Collection;
import java.util.Map;

public interface GenerateManager {

    /**
     * 生成代码
     *
     * @param mdFiles
     * @return
     */
    GenerateContext generate(Collection<MdFile> mdFiles);

    GenerateContext generate(Collection<MdFile> mdFiles, Map<String, Object> hintMap);
}
