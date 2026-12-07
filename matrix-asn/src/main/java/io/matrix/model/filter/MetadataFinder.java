package io.matrix.model.filter;

import io.matrix.model.MdKind;
import io.matrix.model.Metadata;

import java.util.List;

/**
 * 新版Metadata过滤器 - 基于Visitor+Filter架构
 */
public class MetadataFinder {

    /**
     * 在任意Metadata中查找指定类型的元素
     */
    public static List<? extends Metadata> findAll(Metadata root, ElementFilter<FilterContext> filter) {
        return findAll(root, null, filter);
    }

    /**
     * 在任意Metadata中查找指定类型的元素
     */
    public static List<? extends Metadata> findAll(Metadata root, MdKind kind, ElementFilter<FilterContext> filter) {
        FilterContext context = FilterContext.findAll(kind);

        FilterVisitor visitor = new FilterVisitor(filter);
        root.accept(visitor, context);

        return visitor.getResult();
    }

    /**
     * 在任意Metadata中查找第一个匹配的元素
     */
    public static <T extends Metadata> T findFirst(Metadata root, ElementFilter<FilterContext> filter) {
        return findFirst(root, null, filter);
    }

    /**
     * 在任意Metadata中查找第一个匹配的元素
     */
    public static <T extends Metadata> T findFirst(Metadata root, MdKind kind, ElementFilter<FilterContext> filter) {
        FilterContext context = FilterContext.findFirst(kind);

        FilterVisitor visitor = new FilterVisitor(filter);
        root.accept(visitor, context);

        return visitor.getFirst();
    }
}