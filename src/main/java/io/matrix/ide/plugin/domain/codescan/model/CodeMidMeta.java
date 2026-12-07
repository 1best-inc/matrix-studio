package io.matrix.ide.plugin.domain.codescan.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.intellij.psi.PsiElement;
import com.intellij.psi.SmartPointerManager;
import com.intellij.psi.SmartPsiElementPointer;
import io.matrix.ide.plugin.util.ThreadUtil;
import io.matrix.model.Metadata;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Data
public class CodeMidMeta {
    private String codeFqn;
    private final boolean isPlatformPreset;
    private boolean isBuiltIn;
    private String presentableText;
    private boolean isFake;
    private String realFqn;
    private boolean isSkipStubs;
    private int scanDeep;
    @JsonIgnore
    private SmartPsiElementPointer<PsiElement> refPsiElement;
    @JsonIgnore
    private PsiElement codeRef;
    private Metadata metaRef;
    private final List<Metadata> otherMetas;
    private boolean finishScan;
    private Set<String> dependences;
    private Set<String> depTypes;

    public CodeMidMeta(String codeFqn, PsiElement psiElement, boolean isPlatformPreset) {
        this.codeFqn = codeFqn;
        this.isPlatformPreset = isPlatformPreset;
        this.refPsiElement = (psiElement != null) ? ThreadUtil.read(() -> SmartPointerManager.createPointer(psiElement)) : null;
        this.codeRef = (this.refPsiElement != null) ? this.refPsiElement.getElement() : null;
        this.otherMetas = new ArrayList<>();
    }

    public final void addOtherMeta(Metadata metadata) {
        this.otherMetas.add(metadata);
        addRefToThis(metadata);
        registryToScanContext(metadata);
    }

    public final void finish() {
        this.finishScan = true;
    }

    private void registryToScanContext(Metadata meta) {
        ScanContext.globalScanContext().bind(meta);
    }

    public final void bindCodeMidMeta(Metadata meta, CodeMidMeta codeMidMeta) {
        // TODO: Implement this method
    }

    private void addRefToThis(Metadata meta) {
        bindCodeMidMeta(meta, this);
    }

    @JsonIgnore
    public final List<Metadata> getAllMeta() {
        List<Metadata> rs = new ArrayList<>(otherMetas);
        if (this.metaRef != null) {
            rs.add(this.metaRef);
        }
        return rs;
    }
}
