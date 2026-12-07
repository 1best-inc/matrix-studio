package io.matrix.model.file;

import io.matrix.model.MetaContext;
import io.matrix.model.Metadata;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
public interface MdContainable extends Metadata {
    String getName();

    void setName(String name);

    String getCodeName();

    void setCodeName(String codeName);

    String getNamespace();

    void setNamespace(String namespace);

    String getGlobalId();

    String getValidNamespace();

    String validQname();

    String getQname();

    String genNamespace();

    String genAndUpdateNamespace();

    String childrenNamespacePrefix();

    String getNamespacePrefix();

    boolean isNamespaceMatch(String namespace);

    @Override
    default void updateContext(MetaContext context) {
        genAndUpdateNamespace();
    }
}
