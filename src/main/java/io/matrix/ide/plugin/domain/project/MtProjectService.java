package io.matrix.ide.plugin.domain.project;

import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import io.matrix.avro.Schema;
import io.matrix.ide.plugin.domain.config.CustomConfigService;
import io.matrix.ide.plugin.idea.anaction.design.ActionType;
import io.matrix.ide.plugin.psi.PsiMetaMapper;
import io.matrix.idl.parser.MdParseListener;
import io.matrix.model.MdBlueprint;
import io.matrix.model.StringExt;
import io.matrix.model.archetype.MdArchetype;
import io.matrix.model.archetype.MdSchema;
import io.matrix.model.file.MdFile;
import io.matrix.plugin.domain.config.ConfigManager;

import java.util.*;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/9
 * @description 描述
 */
@Service(Service.Level.PROJECT)
public final class MtProjectService {
    private final Project project;
    private final ConfigManager configManager;
    private MdArchetype myArchetype;
    private Map<String, String> templateMap = new HashMap<>();

    public MtProjectService(Project project) {
        this.project = project;
        this.configManager = project.getService(CustomConfigService.class);
    }

    /**
     * 设置Archetype，通常在项目初始化或配置变更时调用
     */
    public void setArchetype(MdArchetype archetype) {
        this.myArchetype = archetype;
        // 初始化Archetype环境（如设置ProjectRoot）
        initArchetypeEnv(archetype);
        // 缓存模板
        refreshTemplateCache(archetype);
        // 注册内置Schema和Action
        registerBuildInSchemas(archetype.getSchemas());
        // 注册Archetype的Action
        registerAction(archetype);
    }

    /**
     * 将当前项目的Archetype注入到临时的Blueprint中
     * 用于代码生成时，确保Blueprint拥有正确的架构定义
     */
    public void injectArchetype(MdBlueprint blueprint) {
        if (blueprint == null) {
            return;
        }
        if (blueprint.getArchetype() == null) {
            blueprint.setArchetype(this.myArchetype);
        }
        // 确保Archetype环境已初始化（如果注入的是新对象）
        if (blueprint.getArchetype() != null) {
            initArchetypeEnv(blueprint.getArchetype());
        }
        blueprint.afterAttributesSet();
    }

    /**
     * 兼容旧接口，如果传入Blueprint，则提取其Archetype
     */
    public void setBlueprint(MdBlueprint blueprint) {
        if (blueprint != null && blueprint.getArchetype() != null) {
            setArchetype(blueprint.getArchetype());
        }
    }

    private void initArchetypeEnv(MdArchetype archetype) {
        if (archetype == null) return;
        
        String moduleName = PsiMetaMapper.getFirstModuleName(project);
        if (moduleName != null) {
            String projectRoot = StringExt.substringBeforeFirst(moduleName, "-", moduleName);
            archetype.setProjectRoot(projectRoot);
        }
    }

    private void refreshTemplateCache(MdArchetype archetype) {
        if (archetype == null || archetype.getTemplates() == null) return;
        
        archetype.getTemplates().forEach(template -> {
            templateMap.put(template.getName(), template.getContent());
        });
    }

    public String getTemplateText(MdFile mdFile) {
        return getTemplateText(mdFile.getAssetType());
    }

    public String getTemplateText(String templateName) {
        return templateMap.get(templateName);
    }

    private void registerBuildInSchemas(Collection<MdSchema> mdSchemas) {
        if (mdSchemas == null) {
            return;
        }
        Set<Schema> frameworkSchemas = new HashSet<>();
        mdSchemas.forEach(mdSchema -> {
            if (mdSchema == null) {
                return;
            }
            String namespace = mdSchema.getNamespace();
            String name = mdSchema.getName();
            String description = mdSchema.getDescription();
            boolean isError = mdSchema.isError();
            Schema record = Schema.createRecord(name, description, namespace, isError, Collections.emptyList());
            frameworkSchemas.add(record);
        });
        MdParseListener.setBuildInSchemas(frameworkSchemas);
    }

    public MdArchetype getArchetype() {
        return myArchetype;
    }

    private void registerAction(MdArchetype archetype) {
        if (archetype == null || archetype.getAllActions() == null) {
            return;
        }
        ActionManager actionManager = ActionManager.getInstance();
        archetype.getAllActions().forEach(action -> {
            ActionType actionType = ActionType.of(action.getActionType());
            if (!actionType.isSupport()) {
                return;
            }
            AnAction oldAction = actionManager.getAction(action.getName());
            AnAction newAction = actionType.createAction(action);
            if (oldAction == null) {
                actionManager.registerAction(action.getName(), newAction);
            } else {
                actionManager.replaceAction(action.getName(), newAction);
            }
        });
    }
}
