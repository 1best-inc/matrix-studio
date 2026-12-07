package io.matrix.plugin.domain.codescan;

import io.matrix.plugin.domain.project.ModuleInfo;
import io.matrix.model.element.MdElement;
import io.matrix.model.file.MdFile;

public abstract class ScanManagerImpl implements ScanManager {
    private final ScanRuleManager scanRuleManager;

    public ScanManagerImpl(ScanRuleManager scanRuleManager) {
        this.scanRuleManager = scanRuleManager;
    }

    public ModuleInfo findMatchModule(String fqn) {
        return this.scanRuleManager.findFirstMatchModule(fqn);
    }

    public boolean shouldRelateMeta( String fqn) {
        return false;
    }

    public boolean addFieldImmediately(MdFile metadata,  MdElement csiField) {
        return false;
    }

    public Object scanAllMeta() {
        return null;
    }
}
