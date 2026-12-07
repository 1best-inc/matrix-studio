package io.matrix.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/12/31
 * @description 资源注解
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface CompileUnit {
    String module() default "";
    String domain() default "";
    String name() default "";
    String desc() default "";
    String type() default "UNKNOWN";
    String template() default "";
}