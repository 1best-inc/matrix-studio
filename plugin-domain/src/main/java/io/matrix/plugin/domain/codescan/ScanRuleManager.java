package io.matrix.plugin.domain.codescan;

import io.matrix.plugin.domain.project.ModuleInfo;

import java.util.List;

public interface ScanRuleManager {

    List<ScanRule> findMatch(String fqn);

    void register(ScanRule scanRule);

    void reloadRuleConfig();

    void mergeRulesFromModels();

    ModuleInfo findFirstMatchModule(String fqn);
}
