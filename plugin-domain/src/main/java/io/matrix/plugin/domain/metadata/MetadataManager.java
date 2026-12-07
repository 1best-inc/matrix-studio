package io.matrix.plugin.domain.metadata;

import io.matrix.model.file.MdFile;

import java.util.Map;

public interface MetadataManager {

    <T extends MdFile> T findByQname(String qname, Class<T> metaClazz);

    <T extends MdFile> Map<String, T> findAll();

    default <T extends MdFile> Map<String, T> findByModule(String module) {
        return findBy(module, null);
    }

    default <T extends MdFile> Map<String, T> findByNamespace(String namespace) {
        return findBy(null, namespace);
    }

    <T extends MdFile> Map<String, T> findBy(String module, String namespace);

    void updateMetadataCache();

}
