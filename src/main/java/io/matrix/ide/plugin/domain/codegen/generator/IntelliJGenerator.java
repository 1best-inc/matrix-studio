package io.matrix.ide.plugin.domain.codegen.generator;

import cn.hutool.core.collection.CollUtil;
import com.intellij.openapi.project.Project;
import io.matrix.codegen.CodeAccess;
import io.matrix.codegen.GenerateContext;
import io.matrix.codegen.GenerateSetting;
import io.matrix.codegen.TemplateEngine;
import io.matrix.codegen.generator.AbstractGenerator;
import io.matrix.codegen.loader.ExtensionUtil;
import io.matrix.ide.plugin.idea.anaction.design.ParamCollectWizard;
import io.matrix.ide.plugin.util.ThreadUtil;
import io.matrix.model.archetype.MdAction;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * IntelliJ代码生成器(应该写在idea插件的模块中)
 */
public class IntelliJGenerator extends AbstractGenerator {

    public static final String HINT_PROJECT = "project";

    public IntelliJGenerator() {
        super(null);
    }

    @Override
    public void setSetting(GenerateSetting setting) {
        if (setting == null) {
            return;
        }
        setting.putExtra(TemplateEngine.EXTENSION_KEY, "idea");
        super.setSetting(setting);
    }

    @Override
    protected List<Supplier<List<Runnable>>> postProcessing(GenerateContext context) {
        Project project = context.getHint(HINT_PROJECT);
        MdAction mdAction = context.getGenerateAction();
        // 收集动作执行参数
        if (mdAction != null && CollUtil.isNotEmpty(mdAction.getCollectors())) {
            ParamCollectWizard wizard = new ParamCollectWizard(project, "收集生成参数", mdAction.getCollectors());
            Map<String, Object> paramMap = wizard.collectParams();
            paramMap.forEach(context::putHint);
            paramMap.forEach(setting::putExtra);
            context.resetBasePackage();
        }
        // 同步执行无需返回执行Runnable列表
        return null;
    }

    @Override
    protected CodeAccess getAccess() {
        String extension = setting.getExtension(CodeAccess.EXTENSION_KEY, "idea");
        return ExtensionUtil.load(IntelliJGenerator.class.getClassLoader(), CodeAccess.class, extension);
    }

    @Override
    protected void doExecute(GenerateContext ctx, List<Supplier<List<Runnable>>> allSteps) {
        Project project = ctx.getHint(HINT_PROJECT);
        ThreadUtil.runStageTasks(project, "Matrix Code Generation", allSteps);
    }
}
