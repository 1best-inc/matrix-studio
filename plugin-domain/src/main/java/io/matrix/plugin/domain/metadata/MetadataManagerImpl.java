package io.matrix.plugin.domain.metadata;

import cn.hutool.core.util.StrUtil;
import io.matrix.model.file.MdFile;
import io.matrix.plugin.domain.config.ConfigManager;
import io.matrix.plugin.domain.metadata.cache.MetadataCaches;
import io.matrix.plugin.domain.user.UserManager;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public abstract class MetadataManagerImpl implements MetadataManager {
    protected final MetadataCaches metadataCaches;
    protected final UserManager userManager;
    protected final ConfigManager configManager;

    protected MetadataManagerImpl(ConfigManager configManager, UserManager userManager, MetadataCaches metadataCaches) {
        this.metadataCaches = metadataCaches;
        this.userManager = userManager;
        this.configManager = configManager;
    }

    @Override
    public <T extends MdFile> T findByQname(String qname, Class<T> metaClass) {
        return metadataCaches.findByQname(qname, metaClass);
    }

    @Override
    public <T extends MdFile> Map<String, T> findAll() {
        return findBy(null, null);
    }

    @Override
    public <T extends MdFile> Map<String, T> findBy(String module, String namespace) {
        return metadataCaches.findBy(module, namespace);
    }

    @Override
    public void updateMetadataCache() {
        String appCode = configManager.getAppCode();
        if (StrUtil.isNotBlank(appCode)) {
//            List<MdFile> newModules = this.metadataGateway.getAllMetadata(appCode);
//            this.metadataCaches.replaceAll(newModules);
        }
    }

    public <T extends MdFile> List<T> filterBy(Class<T> clazz, Predicate<T> predicate) {
        return metadataCaches.listBy(clazz, predicate);
    }

}
