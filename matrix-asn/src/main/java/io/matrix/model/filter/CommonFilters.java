package io.matrix.model.filter;

import io.matrix.annotation.DomainObjectType;
import io.matrix.model.*;
import io.matrix.model.context.MdBoundedContext;
import io.matrix.model.element.MdField;
import io.matrix.model.file.MdDomainObject;
import io.matrix.model.file.MdFile;

/**
 * 常用过滤器工厂类 - 适配FilterContext架构
 */
public final class CommonFilters {

    /**
     * 按名称过滤
     */
    public static ElementFilter<FilterContext> byName(String name) {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            return current != null && name != null && name.equals(current.getName());
        };
    }

    /**
     * 按名称模糊匹配过滤
     */
    public static ElementFilter<FilterContext> byNameContains(String keyword) {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            return current != null && current.getName() != null &&
                    current.getName().toLowerCase().contains(keyword.toLowerCase());
        };
    }

    /**
     * 按CodeName过滤
     */
    public static ElementFilter<FilterContext> byCodeName(String codeName) {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            return current != null && codeName != null && codeName.equals(current.getCodeName());
        };
    }

    /**
     * 按Kind类型过滤
     */
    public static ElementFilter<FilterContext> byKind(MdKind kind) {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            return current != null && kind.equals(current.getKind());
        };
    }

    /**
     * 按Kind组过滤
     */
    public static ElementFilter<FilterContext> byKindGroup(MdKindGroup group) {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            return current != null && current.getKind().getGroup().equals(group);
        };
    }

    /**
     * 按注解过滤
     */
    public static ElementFilter<FilterContext> byAnnotation(String annotationName) {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            if (current instanceof MdAnnotator) {
                MdAnnotator annotator = (MdAnnotator) current;
                return annotator.getAnnotations() != null &&
                        annotator.getAnnotations().stream()
                                .anyMatch(annotation -> annotationName.equals(annotation.getName()));
            }
            return false;
        };
    }

    /**
     * 按AssetType过滤
     */
    public static ElementFilter<FilterContext> byAssetType(String assetType) {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            if (current instanceof MdFile) {
                MdFile file = (MdFile) current;
                return assetType != null && assetType.equals(file.getAssetType());
            }
            return false;
        };
    }

    /**
     * 按主注解过滤
     */
    public static ElementFilter<FilterContext> byPrimaryAnnotation(String annotationName) {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            if (current instanceof MdAnnotator) {
                MdAnnotator annotator = (MdAnnotator) current;
                return annotationName.equals(annotator.getPrimaryAnnotation());
            }
            return false;
        };
    }

    /**
     * 按方法返回类型过滤（仅适用于MdMethod）
     */
    public static ElementFilter<FilterContext> byReturnType(String returnType) {
        return ctx -> {
            if (ctx.getMethod() != null) {
                return returnType.equals(ctx.getMethod().getReturnType());
            }
            return false;
        };
    }

    /**
     * 按是否继承过滤（仅适用于MdMethod）
     */
    public static ElementFilter<FilterContext> byInherited(boolean inherited) {
        return ctx -> {
            if (ctx.getMethod() != null) {
                return Boolean.valueOf(inherited).equals(ctx.getMethod().getInherited());
            }
            return false;
        };
    }

    /**
     * 按领域过滤
     */
    public static ElementFilter<FilterContext> byDomain(String domain) {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            if (current instanceof MdAnnotator) {
                MdAnnotator annotator = (MdAnnotator) current;
                return domain.equals(annotator.getFirstProperty("domain", null));
            }
            return false;
        };
    }

    /**
     * 按扩展属性过滤
     */
    public static ElementFilter<FilterContext> byExtAttr(String key, String value) {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            return current != null && value != null && value.equals(current.getExtAttr(key));
        };
    }

    /**
     * 按扩展属性存在性过滤
     */
    public static ElementFilter<FilterContext> hasExtAttr(String key) {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            return current != null && current.getExtAttr(key) != null;
        };
    }

    /**
     * 按GlobalId过滤
     */
    public static ElementFilter<FilterContext> byGlobalId(String globalId) {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            return current != null && globalId != null && globalId.equals(current.getGlobalId());
        };
    }

    /**
     * 按GlobalId前缀过滤
     */
    public static ElementFilter<FilterContext> byGlobalIdPrefix(String prefix) {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            if (current != null) {
                String globalId = current.getGlobalId();
                return globalId != null && globalId.startsWith(prefix);
            }
            return false;
        };
    }

    /**
     * 过滤聚合根
     */
    public static ElementFilter<FilterContext> byAggregateRoot() {
        return ctx -> {
            if (ctx.getFile() instanceof MdDomainObject) {
                MdDomainObject domainObject = (MdDomainObject) ctx.getFile();
                return DomainObjectType.AGGREGATE_ROOT.equals(domainObject.getObjectType());
            }
            return false;
        };
    }

    /**
     * 过滤实体
     */
    public static ElementFilter<FilterContext> byEntity() {
        return ctx -> {
            if (ctx.getFile() instanceof MdDomainObject) {
                MdDomainObject domainObject = (MdDomainObject) ctx.getFile();
                return DomainObjectType.ENTITY_OBJECT.equals(domainObject.getObjectType());
            }
            return false;
        };
    }

    /**
     * 过滤聚合根和实体（不包括值对象）
     */
    public static ElementFilter<FilterContext> byAggregateRootOrEntity() {
        return ctx -> {
            if (ctx.getFile() instanceof MdDomainObject) {
                MdDomainObject domainObject = (MdDomainObject) ctx.getFile();
                DomainObjectType type = domainObject.getObjectType();
                return DomainObjectType.AGGREGATE_ROOT.equals(type) ||
                        DomainObjectType.ENTITY_OBJECT.equals(type);
            }
            return false;
        };
    }

    /**
     * 过滤聚合根和实体（不包括值对象），并按domainCode过滤
     */
    public static ElementFilter<FilterContext> byAggregateRootOrEntity(String domainCode) {
        return ctx -> {
            if (ctx.getFile() instanceof MdDomainObject) {
                MdDomainObject domainObject = (MdDomainObject) ctx.getFile();
                // 先检查domainCode是否匹配
                if (domainCode != null && !domainCode.equals(domainObject.getDomainCode())) {
                    return false;
                }
                DomainObjectType type = domainObject.getObjectType();
                return DomainObjectType.AGGREGATE_ROOT.equals(type) ||
                        DomainObjectType.ENTITY_OBJECT.equals(type);
            }
            return false;
        };
    }

    /**
     * 通用版本 - 过滤聚合根，适用于所有Metadata类型
     */
    public static ElementFilter<FilterContext> byAggregateRootGeneric() {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            if (current instanceof MdDomainObject) {
                MdDomainObject domainObject = (MdDomainObject) current;
                return DomainObjectType.AGGREGATE_ROOT.equals(domainObject.getObjectType());
            }
            return false;
        };
    }

    /**
     * 通用版本 - 过滤实体，适用于所有Metadata类型
     */
    public static ElementFilter<FilterContext> byEntityGeneric() {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            if (current instanceof MdDomainObject) {
                MdDomainObject domainObject = (MdDomainObject) current;
                return DomainObjectType.ENTITY_OBJECT.equals(domainObject.getObjectType());
            }
            return false;
        };
    }

    /**
     * 通用版本 - 过滤聚合根和实体（不包括值对象），适用于所有Metadata类型
     */
    public static ElementFilter<FilterContext> byAggregateRootOrEntityGeneric() {
        return ctx -> {
            Metadata current = getCurrentMetadata(ctx);
            if (current instanceof MdDomainObject) {
                MdDomainObject domainObject = (MdDomainObject) current;
                DomainObjectType type = domainObject.getObjectType();
                return DomainObjectType.AGGREGATE_ROOT.equals(type) ||
                        DomainObjectType.ENTITY_OBJECT.equals(type);
            }
            return false;
        };
    }

    /**
     * 组合过滤器 - 匹配所有条件
     */
    @SafeVarargs
    public static ElementFilter<FilterContext> allOf(ElementFilter<FilterContext>... filters) {
        return ctx -> {
            for (ElementFilter<FilterContext> filter : filters) {
                if (!filter.test(ctx)) {
                    return false;
                }
            }
            return true;
        };
    }

    /**
     * 组合过滤器 - 匹配任一条件
     */
    @SafeVarargs
    public static ElementFilter<FilterContext> anyOf(ElementFilter<FilterContext>... filters) {
        return ctx -> {
            for (ElementFilter<FilterContext> filter : filters) {
                if (filter.test(ctx)) {
                    return true;
                }
            }
            return false;
        };
    }

    /**
     * 空过滤器 - 匹配所有元素
     */
    public static ElementFilter<FilterContext> all() {
        return ctx -> true;
    }

    /**
     * 空过滤器 - 不匹配任何元素
     */
    public static ElementFilter<FilterContext> none() {
        return ctx -> false;
    }

    // === 辅助方法 ===

    /**
     * 从FilterContext中获取当前正在处理的Metadata对象
     */
    private static Metadata getCurrentMetadata(FilterContext ctx) {
        MdKind kind = ctx.getKind();
        if (kind == null) {
            return ctx.getFile();
        }
        switch (kind) {
            case BLUEPRINT:
                return ctx.getBlueprint();
            case ARCHETYPE:
                return ctx.getArchetype();
            case ARCH_ACTION:
                return ctx.getAction();
            case ARCH_ASSET:
                return ctx.getComponent();
            case ARCH_LAYER:
                return ctx.getLayer();
            case ARCH_BOUNDED_CONTEXT:
                return ctx.getBoundedContext();
            case METHOD:
                return ctx.getMethod();
            case FIELD:
                return ctx.getField();
            default:
                if (kind.getGroup() == MdKindGroup.FILE) {
                    return ctx.getFile();
                }
                return null;
        }
    }

    /**
     * 按字段类型过滤（仅适用于MdField）
     */
    public static ElementFilter<FilterContext> byFieldType(MdType fieldType) {
        return ctx -> {
            if (ctx.getField() != null) {
                MdField field = ctx.getField();
                return field.getTypeInfo() != null && fieldType.equals(field.getTypeInfo().getType());
            }
            return false;
        };
    }

    /**
     * 过滤List类型字段
     */
    public static ElementFilter<FilterContext> byListField() {
        return byFieldType(MdType.LIST);
    }

    /**
     * 过滤Map类型字段
     */
    public static ElementFilter<FilterContext> byMapField() {
        return byFieldType(MdType.MAP);
    }

    /**
     * 过滤实体类型字段
     */
    public static ElementFilter<FilterContext> byEntityField() {
        return ctx -> {
            if (ctx.getField() != null && ctx.getBlueprint() != null) {
                MdField field = ctx.getField();
                if (field.getTypeInfo() != null && field.getTypeInfo().getObjectName() != null) {
                    String simpleName = field.getTypeInfo().getObjectName().getName();

                    // 从Blueprint中查找对应的MdFile
                    MdFile mdFile = findMdFileByName(ctx.getBlueprint(), simpleName);
                    if (mdFile instanceof MdAnnotator) {
                        MdAnnotator annotator = (MdAnnotator) mdFile;
                        String type = annotator.getPrimaryProperty("type", "");
                        // 实体类型包括ENTITY_OBJECT和AGGREGATE_ROOT
                        return "ENTITY_OBJECT".equals(type) || "AGGREGATE_ROOT".equals(type);
                    }
                }
            }
            return false;
        };
    }

    /**
     * 过滤值对象类型字段
     */
    public static ElementFilter<FilterContext> byDomainTypeField(String domainType) {
        return ctx -> {
            if (ctx.getField() != null && ctx.getBlueprint() != null) {
                MdField field = ctx.getField();
                MdTypeInfo typeInfo = field.getTypeInfo();
                if (typeInfo != null && typeInfo.getType() == MdType.STRUCTURE_OBJECT) {
                    String simpleName = field.getType();
                    MdFile mdFile = findMdFileByName(ctx.getBlueprint(), simpleName);
                    String type = mdFile.getPrimaryProperty("type", "");
                    return domainType.equals(type);
                }
            }
            return false;
        };
    }

    /**
     * 从Blueprint中根据名称查找MdFile
     */
    private static MdFile findMdFileByName(MdBlueprint blueprint, String name) {
        if (blueprint == null || blueprint.getBoundedContexts() == null) {
            return null;
        }

        for (MdBoundedContext context : blueprint.getBoundedContexts()) {
            if (context.getFiles() != null) {
                for (MdFile file : context.getFiles()) {
                    if (name.equals(file.getName())) {
                        return file;
                    }
                }
            }
        }
        return null;
    }
}