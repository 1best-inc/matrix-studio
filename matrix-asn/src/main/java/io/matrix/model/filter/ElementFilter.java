package io.matrix.model.filter;

import java.util.function.Predicate;

/**
 * 元素过滤器接口
 * 用于在MdBlueprint中查找和过滤元素
 */
@FunctionalInterface
public interface ElementFilter<T> extends Predicate<T> {
    
    /**
     * 测试元素是否匹配过滤条件
     * @param context 要测试的元素
     * @return 如果元素匹配则返回true
     */
    @Override
    boolean test(T context);
    
    /**
     * 组合过滤器 - AND操作
     */
    default ElementFilter<T> and(ElementFilter<T> other) {
        return element -> this.test(element) && other.test(element);
    }
    
    /**
     * 组合过滤器 - OR操作
     */
    default ElementFilter<T> or(ElementFilter<T> other) {
        return element -> this.test(element) || other.test(element);
    }
    
    /**
     * 取反过滤器
     */
    default ElementFilter<T> negate() {
        return element -> !this.test(element);
    }
}