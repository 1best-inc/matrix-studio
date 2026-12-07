package io.matrix.ide.plugin.domain.codegen.engine;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.fileTypes.PlainTextFileType;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiFileFactory;
import com.intellij.util.Function;
import io.matrix.ide.plugin.domain.codegen.CodeTemplateService;
import io.matrix.ide.plugin.template.GenerateInfoBase;
import io.matrix.model.MdBlueprint;
import io.matrix.model.file.MdFile;
import org.jetbrains.java.generate.GenerationUtil;

import java.util.Collections;
import java.util.HashMap;

public class PlainTextEngine implements GenerationEngine {
    private static final Logger LOG = Logger.getInstance(JavaParserEngine.class);

    @Override
    public PsiElement generateAsset(GenerationContext ctx) {
        Project project = ctx.getProject();
        MdFile mdFile = ctx.getMdFile();
        MdBlueprint blueprint = ctx.getBlueprint();

        if (mdFile == null) {
            return null;
        }

        try {
            CodeTemplateService templateService = project.getService(CodeTemplateService.class);
            GenerateInfoBase<MdFile> info = templateService.getGenerateInfo(project, mdFile, true);
            if (info == null) {
                return null;
            }
            info.setBlueprint(blueprint);
            PsiDirectory directory = info.getDirectory();
            if (directory == null) {
                LOG.error("Error generating plain text");
                return null;
            }
            PsiFileFactory fileFactory = PsiFileFactory.getInstance(project);
            Function<String, String> calculateTemplateText =
                    currentTemplate -> GenerationUtil.velocityGenerateCode(null, Collections.emptyList(), Collections.emptyList(), new HashMap<>(), info.getPropMap(), currentTemplate, 0, false, false);
            String plainText = calculateTemplateText.fun(info.getTemplateText());
            String fileName = info.getCtxProperty("fileName");
            PsiFile psiFile = fileFactory.createFileFromText(fileName, PlainTextFileType.INSTANCE, plainText);
            directory.add(psiFile);
            return psiFile;
        } catch (Exception e) {
            LOG.error("Error generating class with JavaParser", e);
            return null;
        }
    }

    @Override
    public PsiElement syncAsset(GenerationContext ctx) {
        // TODO 暂不支持增量生成
        return null;
    }
}
