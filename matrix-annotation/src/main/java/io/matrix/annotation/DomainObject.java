package io.matrix.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static io.matrix.annotation.DomainObjectType.ENTITY_OBJECT;
import static io.matrix.annotation.PersistStrategy.INHERIT;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/12/31
 * @description 聚合根注解
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface DomainObject {
    String domain();
    String name() default "";
    String desc() default "";
    DomainObjectType type() default ENTITY_OBJECT;
    PersistStrategy strategy() default INHERIT;
}