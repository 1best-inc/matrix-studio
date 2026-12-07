package io.matrix.model;

public enum MetaLayer {
    NONE(null),
    ENTRY_BFF("adapter-bff"),
    ENTRY_BG("adapter-bg"),
    API("api"),
    CLIENT("client"),
    APP("application"),
    DOMAIN("domain"),
    INFRA("infrastructure"),
    ANY(null);

    private final String modulePostfix;

    MetaLayer(String modulePostfix) {
        this.modulePostfix = modulePostfix;
    }

    public String getModulePostfix() {
        return modulePostfix;
    }

    public String guessModuleName(String baseName) {
        if (modulePostfix == null) {
            throw new IllegalStateException("Cannot guess module name for " + this);
        }
        return baseName + (modulePostfix == null ? "" : "-" + modulePostfix);
    }
}
