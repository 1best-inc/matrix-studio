package io.matrix.annotation;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(DomainStates.class)
public @interface DomainState {
    String name() default "";
    String desc() default "";
}