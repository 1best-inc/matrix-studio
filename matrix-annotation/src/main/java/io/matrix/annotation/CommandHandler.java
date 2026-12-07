package io.matrix.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/12/31
 * @description 命令处理器注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface CommandHandler {
    String name() default "";
    String desc() default "";
    String template() default "";
    String[] steps() default {};
}