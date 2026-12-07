package io.matrix.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 定时任务处理器注解
 * 
 * 用于标记 Avro Protocol 为定时任务处理器，生成相应的定时任务处理服务。
 *
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @see Scheduler
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface JobProcessor {
    
    /**
     * 处理器名称
     */
    String name() default "";
    
    /**
     * 所属领域
     */
    String domain();
    
    /**
     * 处理器描述
     */
    String desc() default "";
}