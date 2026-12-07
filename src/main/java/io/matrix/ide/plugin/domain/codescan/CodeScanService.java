package io.matrix.ide.plugin.domain.codescan;

import cn.hutool.core.collection.CollUtil;
import com.intellij.lang.java.JavaLanguage;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleUtilCore;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiClass;
import com.intellij.psi.search.GlobalSearchScopes;
import com.intellij.psi.search.SearchScope;
import com.intellij.psi.search.searches.AllClassesSearch;
import com.intellij.util.Query;
import io.matrix.ide.plugin.domain.codescan.model.CodeMidMeta;
import io.matrix.ide.plugin.domain.codescan.model.GlobalScanContext;
import io.matrix.ide.plugin.domain.codescan.model.ScanContext;
import io.matrix.ide.plugin.domain.codescan.model.ScanResult;
import io.matrix.ide.plugin.domain.config.CustomConfigService;
import io.matrix.ide.plugin.domain.metadata.MtMetadataService;
import io.matrix.idl.parser.MdModelParser;
import io.matrix.idl.parser.MdParseListener;
import io.matrix.model.MdBlueprint;
import io.matrix.model.context.MdBoundedContext;
import io.matrix.model.file.MdFile;
import io.matrix.plugin.domain.codescan.ScanManagerImpl;
import io.matrix.plugin.domain.codescan.ScanRule;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

@Service({Service.Level.PROJECT})
public final class CodeScanService extends ScanManagerImpl {
    private final Project project;
    private final PropertyChangeSupport changeSupport;
    private final CustomConfigService customConfigService;
    private volatile ScanResult preScanResult;

    public CodeScanService(Project project) {
        super(project.getService(ScanRuleService.class));
        this.changeSupport = new PropertyChangeSupport(this);
        this.project = project;
        this.customConfigService = project.getService(CustomConfigService.class);
    }

    public ScanResult scanAllMeta() {
        List<PsiClass> classesToScan = getAllClassToScan();
        return scanClasses(classesToScan);
    }

    public ScanResult scanClasses(Collection<PsiClass> psiClasses) {
        GlobalScanContext globalScanContext = ScanContext.globalScanContext();
        for (PsiClass psiClass : psiClasses) {
            CodeMidMeta meta = new CodeMidMeta(psiClass.getQualifiedName(), psiClass, false);
            ScanContext context = new ScanContext(meta, false, false);
            context.setAppCode(customConfigService.getAppCode());
            Module module = ModuleUtilCore.findModuleForPsiElement(psiClass);
            context.setModule(module);
            scanClass(psiClass, context);
        }
        this.validAndFilterCloneResult(globalScanContext);
        ScanResult scanResult = saveScanResult(globalScanContext);
        this.changeSupport.firePropertyChange("preScanResult", null, scanResult);
        return scanResult;
    }

    private void scanClass(PsiClass psiClass, final ScanContext context) {
        ScanRuleService scanRuleService = this.project.getService(ScanRuleService.class);
        List<ScanRule> rules = scanRuleService.findMatch(context);
        if (CollUtil.isEmpty(rules)) {
            return;
        }
        context.start();
        for (ScanRule rule : rules) {
            context.setRule(rule);
            scanClassWithContextReady(context);
        }
        context.finish();
    }

    private void validAndFilterCloneResult(GlobalScanContext globalScanContext) {
        globalScanContext.remove();
        Map<String, CodeMidMeta> finishedFqn = globalScanContext.getFinishedFqn();
        finishedFqn.forEach((k, v) -> {

        });
    }

    private void scanClassWithContextReady(ScanContext context) {
        ScanRule rule = context.getRule();
        rule.getConverter().scan(context);
    }

    private ScanResult saveScanResult(GlobalScanContext globalScanContext) {
        ScanResult scanResult = this.toScanResult(globalScanContext);
        this.preScanResult = scanResult;
        return scanResult;
    }

    private ScanResult toScanResult(GlobalScanContext globalScanContext) {
        ScanResult scanResult = new ScanResult(globalScanContext.getFinishedFqn(), globalScanContext.getIndexedFqn(), globalScanContext.getScanningFqn(), globalScanContext.getErrors());
        scanResult.setGlobalScanContext(globalScanContext);
        return scanResult;
    }

    private List<PsiClass> getAllClassToScan() {
        SearchScope scope = GlobalSearchScopes.projectProductionScope(this.project);
        Query<PsiClass> query = AllClassesSearch.search(scope, this.project);
        List<PsiClass> psiClassList = new ArrayList<>();
        query.forEach((psiClass) -> {
            Intrinsics.checkNotNullParameter(psiClass, "psiClass");
            if (psiClass.getLanguage() instanceof JavaLanguage language) {
                psiClassList.add(psiClass);
            }
        });
        return psiClassList;
    }

    public void registerPropertyChangeSupport(@NotNull PropertyChangeListener listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        this.changeSupport.addPropertyChangeListener(listener);
    }

    public ScanResult getPreScanResult() {
        return this.preScanResult;
    }

    public void cleanScanResult() {
        this.preScanResult = null;
        this.changeSupport.firePropertyChange("preScanResult", null, null);
    }

    public List<MdFile> scanClassAndUpdate(@NotNull PsiClass... psiClasses) {
        return scanAndUpdateClassesAndInner(List.of(psiClasses));
    }

    public void loadLocalFromDesignDir() {
        String basePath = project.getBasePath();
        if (basePath == null) {
            cleanScanResult();
            return;
        }
        Path localDir = Path.of(basePath, "design", "local");
        List<String> filePaths;
        try {
            if (!Files.exists(localDir)) {
                cleanScanResult();
                return;
            }
            filePaths = Files.list(localDir)
                    .filter(p -> Files.isRegularFile(p))
                    .filter(p -> p.getFileName().toString().endsWith(".avdl"))
                    .map(Path::toString)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            cleanScanResult();
            return;
        }
        if (filePaths.isEmpty()) {
            cleanScanResult();
            return;
        }
        MdModelParser parser = new MdModelParser();
        MdBlueprint blueprint = parser.parseFiles(filePaths, MdParseListener.of());
        Map<String, CodeMidMeta> map = new HashMap<>();
        if (blueprint != null && blueprint.getBoundedContexts() != null) {
            for (MdBoundedContext ctx : blueprint.getBoundedContexts()) {
                if (ctx != null && ctx.getFiles() != null) {
                    for (MdFile mdFile : ctx.getFiles()) {
                        CodeMidMeta meta = new CodeMidMeta(mdFile.getQname(), null, false);
                        meta.setMetaRef(mdFile);
                        meta.finish();
                        map.put(mdFile.getQname(), meta);
                    }
                }
            }
        }
        this.preScanResult = new ScanResult(map, new HashMap<>(), new HashMap<>(), new ArrayList<>());
        this.changeSupport.firePropertyChange("preScanResult", null, this.preScanResult);
    }


    public List<MdFile> scanAndUpdateClassesAndInner(Collection<PsiClass> psiClasses) {
        ScanResult scanResult = scanClasses(psiClasses);
        MtMetadataService metadataService = this.project.getService(MtMetadataService.class);
        List<MdFile> mdFiles = scanResult.toMdFiles(metadataService, psiClasses);
        return mdFiles;
    }

    public CodeMidMeta scanDependentClass(@NotNull PsiClass psiClass) {
        String qualifiedName = psiClass.getQualifiedName();
        if (qualifiedName == null) {
            throw new RuntimeException("依赖的类 " + psiClass.getName() + " " + psiClass + " 无 qualifiedName, 请检查！");
        }
        ScanContext scanContext = ScanContext.newDependentContext(new CodeMidMeta(qualifiedName, psiClass, false));
        scanContext.setAppCode(customConfigService.getAppCode());
        scanClass(psiClass, scanContext);
        GlobalScanContext globalScanContext = ScanContext.globalScanContext();
        this.toScanResult(globalScanContext);
        return scanContext.getCodeMidMeta();
    }
}
