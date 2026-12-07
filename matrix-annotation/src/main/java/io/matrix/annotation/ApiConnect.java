package io.matrix.annotation;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiConnect {
    String target() default "";
    String desc() default "";
}