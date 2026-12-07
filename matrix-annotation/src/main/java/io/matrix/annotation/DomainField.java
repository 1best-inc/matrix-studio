package io.matrix.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static io.matrix.annotation.PersistStrategy.INHERIT;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/12/31
 * @description 领域标识注解
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DomainField {
    String name() default "";

    String desc() default "";

    String column() default "";

    String prefix() default "";

    boolean nullable() default true;

    int length() default 255;

    int precision() default 0;

    int scale() default 0;

    String type() default "";

    PersistStrategy strategy() default INHERIT;

    String template() default "";

    boolean select() default true;

    boolean update() default true;

    boolean insert() default true;
}