package io.matrix.model;

import io.matrix.model.visitor.Visitable;

import java.util.Map;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
public interface Metadata extends Visitable {
    String getName();

    String getCodeName();

    MdExtInfo getExt();

    void setExt(MdExtInfo ext);

    String getGlobalId();

    default MdKind getKind() {
        return MdKind.UNKNOWN;
    }

    void updateContext(MetaContext context);

    default Object getExtAttr(String key) {
        MdExtInfo ext = getExt();
        return ext != null ? ext.getAttr(key) : null;
    }

    default void putExtAttr(String key, Object value) {
        MdExtInfo ext = getExt();
        if (ext == null) {
            ext = new MdExtInfo();
            setExt(ext);
        }
        ext.putAttr(key, value);
    }

    default void addAllExtAttr(Map<String, Object> attrs) {
        if (attrs != null && !attrs.isEmpty()) {
            attrs.forEach(this::putExtAttr);
        }
    }
}
