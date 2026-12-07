package io.matrix.model.archetype;

import io.matrix.model.MdExtInfo;
import io.matrix.model.MetaContext;
import io.matrix.model.Metadata;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public abstract class MdArchetypeElement implements Metadata {
    protected String name;
    protected String displayName;
    protected String description;
    protected MdExtInfo ext;
    protected Map<String, Object> attrs = new HashMap<>();

    @Override
    public String getCodeName() {
        return name;
    }

    @Override
    public String getGlobalId() {
        return null;
    }

    @Override
    public void updateContext(MetaContext context) {

    }

    public void afterAttributesSet() {

    }

    public void putAttr(String key, Object value) {
        attrs.put(key, value);
    }

    public <T> T getAttr(String key) {
        return (T) attrs.get(key);
    }

    public <T> T removeAttr(String key) {
        return (T) attrs.remove(key);
    }
}
