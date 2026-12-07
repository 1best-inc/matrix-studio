package io.matrix.plugin.domain.codescan;

import io.matrix.plugin.domain.project.ModuleInfo;
import io.matrix.model.element.MdElement;
import io.matrix.model.file.MdFile;

public interface ScanManager {

    ModuleInfo findMatchModule(String fqn);

    boolean shouldRelateMeta(String fqn);

    boolean addFieldImmediately(MdFile file, MdElement element);

    Object scanAllMeta();
}
