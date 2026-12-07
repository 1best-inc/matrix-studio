package io.matrix.plugin.domain.metadata.cache;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import io.matrix.model.MdKind;
import io.matrix.model.Metadata;
import io.matrix.model.file.MdFile;
import io.matrix.model.module.MdModule;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/2
 * @description 描述
 */
public class MetadataCaches {
    private final PropertyChangeSupport changeSupport = new PropertyChangeSupport(this);
    private final Map<String, Metadata> metadataMap = new ConcurrentHashMap();
    private final Map<String, MdFile> filesMap = new ConcurrentHashMap();
    private final Map<String, MdModule> modulesMap = new ConcurrentHashMap();

    public void registerPropertyChangeSupport(PropertyChangeListener listener) {
        this.changeSupport.addPropertyChangeListener(listener);
    }

    public Metadata put(Metadata metadata) {
        return metadataMap.put(metadata.getGlobalId(), metadata);
    }

    public void replaceAll(Collection<MdFile> files) {
        if (CollUtil.isEmpty(files)) {
            return;
        }
        this.metadataMap.clear();
        this.filesMap.clear();
        for (MdFile meta : files) {
            this.handleMetaResource(meta);
        }
        this.changeSupport.firePropertyChange("mdFileMap", null, null);
    }

    private void handleMetaResource(MdFile meta) {
        if (meta != null) {
            String qname = meta.getQname();
//             MetaUtil.setOwner(meta);
            this.filesMap.put(qname, meta);
        }
    }

    private void putAllMetadata(Collection<Metadata> metadataList) {
        if (CollUtil.isEmpty(metadataList)) {
            return;
        }
        metadataList.forEach((meta) -> {
            String ukId = meta.getGlobalId();
            if (ukId != null) {
                this.metadataMap.put(ukId, meta);
            }
        });
    }

    public boolean checkMdFileMapIsEmpty() {
        return this.filesMap.isEmpty();
    }

    public Collection<MdModule> getAllModulesAndMeta() {
        return this.modulesMap.values();
    }

    public Map<String, MdFile> getAllMdFiles() {
        return this.filesMap;
    }

    public <T extends MdFile> T findByQname(String qname, Class<T> tClass) {
        MdFile meta = this.filesMap.get(qname);
        return meta != null && tClass.isAssignableFrom(meta.getClass()) ? (T) meta : null;
    }

    public void replace(MdFile newOne) {
        this.handleMetaResource(newOne);
    }

    public void remove(MdFile oldOne) {
        String qname = oldOne.getQname();
        this.filesMap.remove(qname);
    }

    public <T extends MdFile> Map<String, T> getMdMap(MdKind kind) {
        HashMap<String, T> map = new HashMap();
        for (Map.Entry<String, MdFile> mdFileEntry : this.filesMap.entrySet()) {
            MdFile mdFile = mdFileEntry.getValue();
            if (kind.equals(mdFile.getKind())) {
                map.put(mdFileEntry.getKey(), (T) mdFile);
            }
        }
        return map;
    }

    public <T extends MdFile> Map<String, T> findBy(String module, String namespace) {
        Collection<? extends MdFile> mdFiles = this.filesMap.values();
        if (StrUtil.isNotBlank(module)) {
            MdModule mdModule = modulesMap.get(module);
            mdFiles = mdModule.getContains();
        }
        if (StrUtil.isBlank(namespace)) {
            return mdFiles.stream()
                    .collect(HashMap::new, (map, mdFile) -> map.put(mdFile.getQname(), (T) mdFile), HashMap::putAll);
        }
        return mdFiles.stream()
                .filter(mdFile -> null != mdFile.getNamespace() && mdFile.getNamespace().startsWith(namespace))
                .collect(HashMap::new, (map, mdFile) -> map.put(mdFile.getQname(), (T) mdFile), HashMap::putAll);
    }

    public <T extends MdFile> List<T> listBy(Class<T> clazz, Predicate<T> predicate) {
        return this.filesMap.values().stream()
                .filter(mdFile -> clazz.isInstance(mdFile))
                .map(mdFile -> (T) mdFile)
                .filter(predicate)
                .toList();
    }

    protected void notifyChange() {
        this.changeSupport.firePropertyChange("mdFileMap", null, null);
    }
}
