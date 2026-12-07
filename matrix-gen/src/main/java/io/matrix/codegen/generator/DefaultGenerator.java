package io.matrix.codegen.generator;

import cn.hutool.core.collection.CollUtil;
import io.matrix.codegen.CodeAccess;
import io.matrix.codegen.GenerateContext;
import io.matrix.codegen.GenerateSetting;
import io.matrix.codegen.loader.ExtensionUtil;

import java.util.List;
import java.util.function.Supplier;

public class DefaultGenerator extends AbstractGenerator {

    public DefaultGenerator() {
        super(null);
    }

    public DefaultGenerator(GenerateSetting setting) {
        super(setting);
    }

    @Override
    protected CodeAccess getAccess() {
        String extension = setting.getExtension(CodeAccess.EXTENSION_KEY, "file");
        return ExtensionUtil.load(CodeAccess.class, extension);
    }

    @Override
    protected void doExecute(GenerateContext ctx, List<Supplier<List<Runnable>>> allSteps) {
        if (CollUtil.isEmpty(allSteps)) {
            return;
        }
        for (Supplier<List<Runnable>> stepSupplier : allSteps) {
            List<Runnable> steps = stepSupplier.get();
            if (steps != null) {
                for (Runnable step : steps) {
                    step.run();
                }
            }
        }
    }
}
