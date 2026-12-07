package io.matrix.codegen.generator;

import io.matrix.avro.Schema;
import io.matrix.codegen.*;
import io.matrix.codegen.helper.GenerateHelper;
import io.matrix.codegen.loader.ExtensionUtil;
import io.matrix.idl.parser.MdModelParser;
import io.matrix.model.MdBlueprint;
import io.matrix.model.Metadata;
import io.matrix.model.archetype.MdAction;
import io.matrix.model.archetype.MdTemplate;
import io.matrix.model.file.MdFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public abstract class AbstractGenerator implements Generator {
    protected GenerateSetting setting;
    protected TemplateEngine templateEngine;

    protected AbstractGenerator(GenerateSetting setting) {
        setSetting(setting);
    }

    @Override
    public GenerateSetting getSetting() {
        return setting;
    }

    @Override
    public void setSetting(GenerateSetting setting) {
        this.setting = setting;
        if (setting != null) {
            this.templateEngine = ExtensionUtil.load(TemplateEngine.class, setting.getExtension(TemplateEngine.EXTENSION_KEY, "velocity"));
        }
    }

    /**
     * 创建生成上下文
     * 子类可以重写此方法以注入自定义的 WriterFactory 和 TemplateEngine
     */
    protected GenerateContext buildContext(MdBlueprint blueprint, Map<String, Object> hintMap, String generateAction) {
        return GenerateContext.builder()
                .result(new ArrayList<>())
                .blueprint(blueprint)
                .hintMap(hintMap)
                .generateAction(generateAction)
                .build();
    }

    /**
     * 规划生成步骤任务
     *
     * 1、创建生成上下文
     * 2、根据架构原型中的初始化动作对每个领域模型进行初始化（生成配套代码）
     * 3、对据蓝图中的所用代码文件使用架构原型中的文件模版生成代码文件
     * 4、使用代码编辑策略对代码进行格式化或合并优化
     * 5、将蓝图中全部代码文件输出到目录或项目空间中
     *
     */
    public List<Supplier<List<Runnable>>> planning(GenerateContext context) {
        List<Supplier<List<Runnable>>> allSteps = new ArrayList<>();
        // 执行前处理
        List<Supplier<List<Runnable>>> preProcessing = preProcessing(context);
        if (preProcessing != null) {
            allSteps.addAll(preProcessing);
        }
        // 2、根据架构原型中的初始化动作对每个领域模型进行初始化（生成配套代码）
        allSteps.add(() -> {
            List<Runnable> initTasks = new ArrayList<>();
            for (Metadata metadata : context.allAggregates()) {
                MdFile mdFile = (MdFile) metadata;
                initTasks.add(() -> generateMeta(mdFile, context));
            }
            return initTasks;
        });

        // 代码处理环节
        allSteps.add(() -> {
            CodeAccess writer = getAccess();
            List<Runnable> generateTasks = new ArrayList<>();
            for (MdFile mdFile : context.getAllFiles()) {
                generateTasks.add(() -> {
                    // 3、对据蓝图中的所用代码文件使用架构原型中的文件模版生成代码文件
                    GeneratedFile file = generateCode(mdFile, context);
                    // 计算文件输出路径
                    String path = writer.getPath(context.getArchetype(), file);
                    // 设置文件输出路径
                    file.setPath(path);
                    // 添加到生成结果中
                    context.addFile(file);
                    // 4、使用代码编辑策略对代码进行格式化或合并优化
                    maintainCode(file, writer);
                });
            }
            return generateTasks;
        });

        // 5、将蓝图中全部代码文件输出到目录或项目空间中
        allSteps.add(() -> {
            CodeAccess writer = getAccess();
            List<Runnable> writeTasks = new ArrayList<>();
            writeTasks.add(() -> {
                // 5、将蓝图中全部代码文件输出到目录或项目空间中
                for (GeneratedFile file : context.getResult()) {
                    writeTo(file, writer);
                }
            });
            return writeTasks;
        });
        // 执行后处理
        List<Supplier<List<Runnable>>> postProcessing = postProcessing(context);
        if (postProcessing != null) {
            allSteps.addAll(postProcessing);
        }
        return allSteps;
    }

    /**
     * 2、根据架构原型中的初始化动作对每个领域模型进行初始化（生成配套代码）
     */
    protected void generateMeta(MdFile mdFile, GenerateContext ctx) {
        MdAction action = ctx.getGenerateAction();
        if (action == null) {
            throw new RuntimeException("未定义初始化动作");
        }
        if (null == action.getTemplateRef()) {
            throw new RuntimeException("未找到对应模版定义");
        }
        Map<String, Object> propMap = new HashMap<>();
        propMap.putAll(ctx.getHintMap());
        propMap.put("context", ctx);
        propMap.put("basePackage", ctx.getBasePackage());
        if (null != ctx.getParamMap()) {
            propMap.putAll(ctx.getParamMap());
        }
        MdTemplate template = ctx.getTemplate(action);
        TemplateEngine.EvalResult result = templateEngine.evaluate(template.getContent(), propMap, mdFile);
        MdModelParser parser = new MdModelParser();
        Schema[] schemas = GenerateHelper.getSchemas(ctx.getBlueprint());
        MdBlueprint blueprint = parser.parseJoined(result.getContent(), schemas);
        parser.merge(ctx.getBlueprint(), blueprint);
    }

    // 执行后处理(后置处理只能是异步执行)
    protected List<Supplier<List<Runnable>>> postProcessing(GenerateContext context) {
        return null;
    }

    // 执行前处理
    protected List<Supplier<List<Runnable>>> preProcessing(GenerateContext context) {
        return null;
    }

    /**
     * 3、对据蓝图中的所用代码文件使用架构原型中的文件模版生成代码文件
     */
    protected GeneratedFile generateCode(MdFile mdFile, GenerateContext ctx) {
        MdTemplate template = GenerateHelper.getTemplate(ctx.getArchetype(), mdFile);
        Map<String, Object> propMap = new HashMap<>();
        propMap.put("context", ctx);
        propMap.put("basePackage", ctx.getBasePackage());
        // TODO: 添加属性
        TemplateEngine.EvalResult result = templateEngine.evaluate(template.getContent(), propMap, mdFile);
        String fileName = result.getCtxProperty("fileName");
        return GeneratedFile.builder()
                .content(result.getContent())
                .ctx(ctx)
                .file(mdFile)
                .imports(result.getImports())
                .fileType(ctx.getFileType(mdFile))
                .fileName(fileName)
                .build();
    }

    /**
     * 4、使用代码编辑策略对代码进行格式化或合并优化
     */
    protected void maintainCode(GeneratedFile file, CodeAccess access) {
        CodeEditor editor = ExtensionUtil.load(CodeEditor.class, file.getLanguage());
        if (editor == null) {
            editor = ExtensionUtil.load(CodeEditor.class, "text");
        }
        file.setContent(editor.maintain(file, access));
    }

    /**
     * 5、将蓝图中的代码文件输出到目录或项目空间中
     */
    protected void writeTo(GeneratedFile file, CodeAccess access) {
        try {
            access.write(file, file.getPath(), true);
        } catch (IOException e) {
            // ignore
        }
    }

    /**
     * 获取代码生成器
     */
    protected abstract CodeAccess getAccess();

    /**
     * 执行代码生成
     */
    protected abstract void doExecute(GenerateContext ctx, List<Supplier<List<Runnable>>> allSteps);

    @Override
    public GenerateContext execute(MdBlueprint blueprint, Map<String, Object> hintMap, String generateAction) {
        GenerateContext context = buildContext(blueprint, hintMap, generateAction);
        List<Supplier<List<Runnable>>> allSteps = planning(context);
        doExecute(context, allSteps);
        return context;
    }
}
