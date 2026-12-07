package io.matrix.model.frontend;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Data
@EqualsAndHashCode(callSuper = true)
public class MdFeature extends MdFrontendElement {
    @JsonIgnore
    private Map<String, MdResource> resourceMap;
    @JsonIgnore
    private Map<String, MdRoute> routeMap;
    @JsonIgnore
    private Map<String, MdExtensionPoint> pointMap;
    @JsonIgnore
    private Map<String, MdExtension> extensionMap;

    @JsonIgnore
    public Collection<MdPage> getPages() {
        if (resourceMap == null) return new ArrayList<>();
        return resourceMap.values().stream()
                .filter(Objects::nonNull)
                .filter(r -> r instanceof MdPage)
                .map(r -> (MdPage) r)
                .collect(Collectors.toList());
    }

    @JsonIgnore
    public Collection<MdComponent> getComponents() {
        if (resourceMap == null) return new ArrayList<>();
        return resourceMap.values().stream()
                .filter(Objects::nonNull)
                .filter(r -> r instanceof MdComponent && !(r instanceof MdPage))
                .map(r -> (MdComponent) r)
                .collect(Collectors.toList());
    }

    @JsonIgnore
    public MdPage getPage(String name) {
        if (resourceMap == null) return null;
        MdResource r = resourceMap.get(name);

        return r instanceof MdPage ? (MdPage) r : null;
    }

    @JsonIgnore
    public MdComponent getComponent(String name) {
        if (resourceMap == null) return null;
        MdResource r = resourceMap.get(name);
        return (r instanceof MdComponent && !(r instanceof MdPage)) ? (MdComponent) r : null;
    }
}
