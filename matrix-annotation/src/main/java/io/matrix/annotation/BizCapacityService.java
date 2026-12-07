package io.matrix.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/2
 * @description 业务能力服务注解（API层）
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface BizCapacityService {
    String name() default "";;
    String desc() default "";
}
