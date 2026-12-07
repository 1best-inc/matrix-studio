package io.matrix.plugin.domain;

import lombok.Data;

@Data
public class ArchPattern {
    public static final ArchPattern DDD_ONION = new ArchPattern(Base.DDD_ONION);
    public static final ArchPattern DDD_TITANS = new ArchPattern(Base.DDD_TITANS);
    public static final ArchPattern DDD_MATRIX = new ArchPattern(Base.DDD_MATRIX);
    public static final ArchPattern DDD_CLEAN = new ArchPattern(Base.DDD_CLEAN);
    public static final ArchPattern DDD_HEXAGONAL = new ArchPattern(Base.DDD_HEXAGONAL);
    public static final ArchPattern MVC = new ArchPattern(Base.MVC);
    public static final ArchPattern ARCH_LESS = new ArchPattern(Base.ARCH_LESS);

    private final Base base;
    private final String name;
    private final String code;

    public ArchPattern(String name, String code, Base base) {
        this.name = name;
        this.code = code;
        this.base = base;
    }

    public ArchPattern(Base base) {
        this(base.getName(), base.getCode(), base);
    }

    public String getArchetype() {
        return base.getArchetype();
    }

    public static ArchPattern of(String code) {
        switch (code) {
            case "DDD_ONION":
                return DDD_ONION;
            case "DDD_MATRIX":
                return DDD_MATRIX;
            case "DDD_CLEAN":
                return DDD_CLEAN;
            case "DDD_HEXAGONAL":
                return DDD_HEXAGONAL;
            case "MVC":
                return MVC;
            case "DDD_TITANS":
                return DDD_TITANS;
            default:
                return ARCH_LESS;
        }
    }

    public enum Base {
        DDD_TITANS("洋葱架构", "ONION", "templates/ddd_titans.yaml"),
        DDD_ONION("洋葱架构", "ONION", "templates/ddd_onion.yaml"),
        DDD_MATRIX("洋葱架构", "MATRIX", "templates/ddd_matrix.yaml"),
        DDD_CLEAN("整洁架构", "CLEAN", null),
        DDD_HEXAGONAL("六边形架构", "HEXAGONAL", null),
        MVC("MVC架构", "MVC", null),
        ARCH_LESS("无模式", "ARCH_LESS", null);

        private final String name;
        private final String code;
        private final String archetype;

        Base(String name, String code, String archetype) {
            this.name = name;
            this.code = code;
            this.archetype = archetype;
        }

        public String getName() {
            return name;
        }

        public String getCode() {
            return code;
        }

        public String getArchetype() {
            return archetype;
        }
    }
}
