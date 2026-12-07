package io.matrix.ide.plugin.domain.metadata;

import com.intellij.openapi.diagnostic.Logger;
import io.matrix.ide.plugin.util.FilesUtil;
import io.matrix.model.archetype.MdArchetype;
import io.matrix.plugin.domain.ArchPattern;
import io.matrix.plugin.domain.config.ConfigFileUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 插件级别的Archetype服务，用于管理所有可用的架构原型
 */
public final class MtArchetypeService {
    private static final Logger LOG = Logger.getInstance(MtArchetypeService.class);

    private final Map<String, MdArchetype> cachedArchetypes = new ConcurrentHashMap<>();

    /**
     * 获取所有支持的架构原型
     */
    public List<MdArchetype> getArchetypes() {
        if (!cachedArchetypes.isEmpty()) {
            return new ArrayList<>(cachedArchetypes.values());
        }
        synchronized (cachedArchetypes) {
            if (!cachedArchetypes.isEmpty()) {
                return new ArrayList<>(cachedArchetypes.values());
            }
            loadBuildInArchetypes();
        }
        return new ArrayList<>(cachedArchetypes.values());
    }

    private void loadBuildInArchetypes() {
        for (ArchPattern.Base base : ArchPattern.Base.values()) {
            String path = base.getArchetype();
            if (path == null || path.isBlank()) {
                continue;
            }
            try {
                String content = FilesUtil.readUtf8Str(path);
                MdArchetype archetype = ConfigFileUtil.parseYaml(content, MdArchetype.class);
                if (archetype != null && archetype.getName() != null) {
                    cachedArchetypes.put(archetype.getName(), archetype);
                }
            } catch (Exception e) {
                LOG.warn("Failed to load archetype from: " + path + ". " + e.getMessage());
            }
        }
    }

    /**
     * 添加或更新架构原型
     * 如果存在同名原型，则进行替换
     *
     * @param archetype 架构原型
     */
    public void addArchetype(MdArchetype archetype) {
        if (archetype == null || archetype.getName() == null) {
            return;
        }
        // 确保初始化
        if (cachedArchetypes.isEmpty()) {
            getArchetypes();
        }
        
        cachedArchetypes.put(archetype.getName(), archetype);
    }
}
