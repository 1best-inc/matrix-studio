package io.matrix.ide.plugin.domain.codescan;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import io.matrix.ide.plugin.domain.codescan.convert.*;
import io.matrix.ide.plugin.domain.codescan.matcher.*;
import io.matrix.ide.plugin.domain.codescan.model.ScanContext;
import io.matrix.ide.plugin.domain.config.AssociationConfigRepo;
import io.matrix.plugin.domain.codescan.ScanConverter;
import io.matrix.plugin.domain.codescan.ScanMatcher;
import io.matrix.plugin.domain.codescan.ScanRule;
import io.matrix.plugin.domain.codescan.ScanRuleManagerImpl;
import io.matrix.plugin.domain.project.ModuleInfo;
import kotlin.NotImplementedError;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@Service({Service.Level.PROJECT})
public final class ScanRuleService extends ScanRuleManagerImpl {
    private final AssociationConfigRepo associationConfigRepo;
    private final Project project;
    private final List<ScanRule> scanRules;
    private volatile boolean scanRuleInitialized;

    public ScanRuleService(Project project) {
        this.associationConfigRepo = project.getService(AssociationConfigRepo.class);
        this.project = project;
        this.scanRules = new ArrayList<>();
    }

    public List<ScanRule> findMatch(@NotNull ScanContext context) {
        return getScanRules().stream()
                .filter(rule -> rule.getMatcher().match(context))
                .toList();
    }

    public List<ScanRule> getScanRules() {
        if (!this.scanRuleInitialized) {
            this.scanRuleInitialized = true;
            this.reloadRuleConfig();
        }
        return this.scanRules;
    }

    @Override
    public List<ScanRule> findMatch(String fqn) {
        throw new NotImplementedError("An operation is not implemented: " + "Not yet implemented");
    }

    @Override
    public void register(ScanRule rule) {
        Intrinsics.checkNotNullParameter(rule, "rule");
        this.getScanRules().add(rule);
    }

    @Override
    public void reloadRuleConfig() {
        this.cleanRules();
        this.tempCreateRuleFromModulesConfig();
    }

    private void tempCreateRuleFromModulesConfig() {
        this.register(this.createRule(ApplicationServiceScanMatcher.class, ApplicationServiceScanConverter.class));
        this.register(this.createRule(BizCapacityServiceScanMatcher.class, BizCapacityServiceScanConverter.class));
        this.register(this.createRule(DataModelScanMatcher.class, DataModelScanConverter.class));
        this.register(this.createRule(DomainEventScanMatcher.class, DomainEventScanConverter.class));
        this.register(this.createRule(DomainServiceScanMatcher.class, DomainServiceScanConverter.class));
        this.register(this.createRule(DomainObjectScanMatcher.class, DomainObjectScanConverter.class));
        this.register(this.createRule(DomainEnumScanMatcher.class, DomainEnumScanConverter.class));
        this.register(this.createRule(DomainEventConsumerScanMatcher.class, DomainEventConsumerScanConverter.class));
        this.register(this.createRule(CompileUnitScanMatcher.class, CompileUnitScanConverter.class));
    }

    private ScanRule createRule(Class<? extends ScanMatcher> matcherClass, Class<? extends ScanConverter> converterClass) {
        try {
            ScanMatcher scanMatcher = matcherClass.newInstance();
            ScanConverter scanConverter = converterClass.newInstance();
            return new ScanRule(scanConverter, scanMatcher);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void cleanRules() {
        this.getScanRules().clear();
    }

    @Override
    public void mergeRulesFromModels() {

    }

    @Override
    public ModuleInfo findFirstMatchModule(String fqn) {
        return null;
    }
}
