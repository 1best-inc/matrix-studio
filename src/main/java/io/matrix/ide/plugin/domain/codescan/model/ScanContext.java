package io.matrix.ide.plugin.domain.codescan.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.intellij.openapi.module.Module;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiField;
import com.intellij.psi.PsiMethod;
import io.matrix.model.MdTypeInfo;
import io.matrix.model.Metadata;
import io.matrix.model.file.MdFile;
import io.matrix.plugin.domain.codescan.ScanRule;
import io.matrix.plugin.domain.project.ModuleInfo;
import lombok.Data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Data
public final class ScanContext {
    private static GlobalScanContext globalScanContext = new GlobalScanContext();
    private final CodeMidMeta codeMidMeta;
    private final boolean isDependent;
    private final boolean isFake;
    private String metaName;
    private Map<String, MdTypeInfo> typeParameters;
    public ScanRule rule;
    private boolean isSkip;
    private boolean isRunning;
    private boolean isFinished;
    private List<ScanContext> ancestors;
    private boolean noDetailCausedByDeep;
    private final Map<String, MdTypeInfo> typeInfoMap;
    private ModuleInfo scanModule;
    @JsonIgnore
    private ScanContext preCurrent;
    private String appCode;
    private Metadata currentMeta;

    public ScanContext(CodeMidMeta codeMidMeta, boolean isDependent, boolean isFake) {
        this.codeMidMeta = codeMidMeta;
        this.isDependent = isDependent;
        this.isFake = isFake;
        this.typeParameters = Collections.emptyMap();
        this.typeInfoMap = new LinkedHashMap<>();
    }

    public static GlobalScanContext globalScanContext() {
        return globalScanContext;
    }

    public static CodeMidMeta findIndexedMeta(String codeFqn) {
        return globalScanContext().getIndexedFqn().get(codeFqn);
    }

    public static MdFile findIndexedFile(String codeFqn) {
        CodeMidMeta codeMidMeta =  findIndexedMeta(codeFqn);
        if (codeMidMeta == null) {
            return null;
        }
        return codeMidMeta.getMetaRef() instanceof MdFile mdFile ? mdFile : null;
    }

    public static ScanContext newDependentContext(CodeMidMeta codeMidMeta) {
        return new ScanContext(codeMidMeta, true, false);
    }

    public Metadata getMainMeta() {
        return this.codeMidMeta.getMetaRef();
    }

    private void setMainMeta(Metadata value) {
        this.codeMidMeta.setMetaRef(value);
    }

    public Metadata getCurrentMeta() {
        if (this.currentMeta != null)
            return this.currentMeta;
        return getMainMeta();
    }

    public void setCurrentMeta(Metadata value) {
        this.currentMeta = value;
        if (getMainMeta() == null) {
            setMainMeta(value);
        } else if (value != null) {
            this.codeMidMeta.addOtherMeta(value);
        }
    }

    public PsiClass getClazz() {
        PsiElement element = codeMidMeta.getCodeRef();
        if (element instanceof PsiClass psiClass) {
            return psiClass;
        }
        return null;
    }

    public PsiField getField() {
        PsiElement element = codeMidMeta.getCodeRef();
        if (element instanceof PsiField psiField) {
            return psiField;
        }
        return null;
    }

    public PsiMethod getMethod() {
        PsiElement element = codeMidMeta.getCodeRef();
        if (element instanceof PsiMethod psiMethod) {
            return psiMethod;
        }
        return null;
    }

    public void start() {
        this.isSkip = false;
        this.isRunning = true;
        this.isFinished = false;
        globalScanContext().start(this.codeMidMeta);
    }

    public void finish() {
        this.codeMidMeta.finish();
        globalScanContext().finish(this.codeMidMeta);
        this.isFinished = true;
        this.isRunning = false;
    }

    public boolean hasContextScanModule() {
        return false;
    }

    public void setModule(Module module) {
        if (module == null) {
            return;
        }
        ModuleInfo moduleInfo = new ModuleInfo();
        moduleInfo.setName(module.getName());
        this.scanModule = moduleInfo;
    }
}
