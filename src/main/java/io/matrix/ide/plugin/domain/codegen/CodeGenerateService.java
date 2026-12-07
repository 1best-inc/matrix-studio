package io.matrix.ide.plugin.domain.codegen;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import io.matrix.codegen.GenerateContext;
import io.matrix.codegen.GenerateSetting;
import io.matrix.codegen.Generator;
import io.matrix.codegen.loader.ExtensionUtil;
import io.matrix.ide.plugin.domain.codegen.generator.IntelliJGenerator;
import io.matrix.ide.plugin.domain.metadata.MtMetadataService;
import io.matrix.ide.plugin.domain.project.MtProjectService;
import io.matrix.model.MdBlueprint;
import io.matrix.model.file.MdFile;
import io.matrix.plugin.domain.codegen.GenerateManagerImpl;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Service({Service.Level.PROJECT})
public final class CodeGenerateService extends GenerateManagerImpl {
    private static final Logger LOG = Logger.getInstance(CodeGenerateService.class);
    private final Project project;
    private final MtProjectService projectService;

    public CodeGenerateService(Project project) {
        super(project.getService(MtMetadataService.class));
        this.projectService = project.getService(MtProjectService.class);
        this.project = project;
    }

    @Override
    public GenerateContext generate(Collection<MdFile> mdFiles) {
        MdBlueprint blueprint = MdBlueprint.of(mdFiles);
        Map<String, Object> hintMap = new HashMap<>();
        hintMap.put(GenerateContext.HINT_BASE_PACKAGE, blueprint.getNamespace());
        return generate(mdFiles, hintMap);
    }

    @Override
    public GenerateContext generate(Collection<MdFile> mdFiles, Map<String, Object> hintMap) {
        MdBlueprint blueprint = MdBlueprint.of(mdFiles);
        projectService.injectArchetype(blueprint);
        hintMap.put(IntelliJGenerator.HINT_PROJECT, project);
        GenerateSetting setting = GenerateSetting.builder()
                .build();
        Generator generator = ExtensionUtil.load(CodeGenerateService.class.getClassLoader(), Generator.class, "idea");
        generator.setSetting(setting);
        return generator.execute(blueprint, hintMap);
    }

//    @Override
//    public Map<String, Runnable> gen4Metas(Collection<MdFile> mdFiles, MdBlueprint blueprint) {
//        Map<String, Runnable> taskMap = new LinkedHashMap<>();
//        Map<PsiElement, GenerationEngine> psiElements = new LinkedHashMap<>();
//
//        mdFiles.forEach(file -> {
//            GenerationEngine engine = GenerationFactory.getEngine(projectService.getArchetype(), file);
//            GenerationContext context = GenerationContext.of(project, blueprint, file);
//            if (engine.exists(context)) {
//                taskMap.put(file.getQname(), () -> {
//                    PsiElement psiElement = engine.syncAsset(context);
//                    if (psiElement != null) {
//                        psiElements.put(psiElement, engine);
//                    }
//                });
//            } else {
//                taskMap.put(file.getQname(), () -> {
//                    PsiElement psiElement = engine.generateAsset(context);
//                    if (psiElement != null) {
//                        psiElements.put(psiElement, engine);
//                    }
//                });
//            }
//        });
//        // TODO: 格式化代码
//        taskMap.put("reformat", () -> {
//            psiElements.forEach((psiElement, engine) -> {
//                try {
//                    engine.formatAsset(psiElement);
//                } catch (Exception e) {
//                    LOG.error("Error formatting code", e);
//                }
//            });
//        });
//        return taskMap;
//    }
}
