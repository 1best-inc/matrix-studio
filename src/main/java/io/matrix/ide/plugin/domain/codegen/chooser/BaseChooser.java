package io.matrix.ide.plugin.domain.codegen.chooser;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.*;
import io.matrix.ide.plugin.domain.codescan.CodeScanService;
import io.matrix.ide.plugin.domain.codescan.model.CodeMidMeta;
import io.matrix.ide.plugin.domain.codescan.model.ScanResult;
import io.matrix.ide.plugin.psi.PsiMetaMapper;
import io.matrix.idl.parser.MdModelParser;
import io.matrix.model.MdBlueprint;
import io.matrix.model.Metadata;
import lombok.Data;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public abstract class BaseChooser {
    private ChooseContext context;

    public boolean isAvailable(@NotNull Project project, Editor editor, PsiElement element) {
        if (element == null) {
            return false;
        }
        this.context = preProcess(project, editor, element);
        return context.isAvailable();
    }

    public abstract ChooseContext preProcess(Project project, Editor editor, PsiElement element);

    public Metadata getChosenMetadata() {
        PsiElement targetElement = context.getTargetElement();

        Metadata metadata = null;
        if (targetElement instanceof PsiMethod psiMethod) {
            metadata = PsiMetaMapper.convertMethod(psiMethod);
        } else if (targetElement instanceof PsiField psiField) {
            metadata = PsiMetaMapper.convertField(psiField, false);
        } else if (targetElement instanceof PsiClass psiClass) {
            String qualifiedName = psiClass.getQualifiedName();
            CodeScanService scanService = context.getProject().getService(CodeScanService.class);
            scanService.scanClasses(getAllClassToScan(psiClass));
            ScanResult scanResult = scanService.getPreScanResult();
            CodeMidMeta codeMidMeta = scanResult.getResultMap().get(qualifiedName);
            if (codeMidMeta != null) {
                metadata = codeMidMeta.getMetaRef();
            }
        } else if (targetElement instanceof PsiFile psiFile && psiFile.getName().endsWith(".avdl")) {
            MdModelParser parser = new MdModelParser();
            MdBlueprint blueprint = parser.parseJoined(psiFile.getText());
            if (blueprint != null) {
                metadata = blueprint;
            }
        }
        return metadata;
    }

    public <E extends PsiElement> E getTargetElement() {
        return (E) context.getTargetElement();
    }

    private List<PsiClass> getAllClassToScan(PsiClass psiClass) {
        if (null == psiClass) {
            return Collections.emptyList();
        }

        PsiFile containingFile = psiClass.getContainingFile();
        if (null == containingFile) {
            return Collections.emptyList();
        }

        PsiDirectory directory = containingFile.getContainingDirectory();
        if (null == directory) {
            return Collections.emptyList();
        }

        return Arrays.stream(directory.getFiles())
                .filter(file -> file instanceof PsiJavaFile)
                .map(file -> ((PsiJavaFile) file).getClasses())
                .flatMap(Arrays::stream)
                .collect(Collectors.toList());
    }

    @Data
    public static class ChooseContext {
        private Project project;
        private Editor editor;
        private PsiElement targetElement;
        private boolean available;

        public ChooseContext() {
        }

        public ChooseContext(Project project, Editor editor) {
            this.project = project;
            this.editor = editor;
        }
    }
}