package io.matrix.annotation;

import java.lang.annotation.Annotation;

/**
 * Matrix注解类名常量定义
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @description Matrix框架中所有注解的类名和Class常量定义
 */
public interface MatrixAnnotations {
    
    // ========== 领域模型注解 ClassName 常量 ==========
    String DOMAIN_OBJECT = DomainObject.class.getName();
    String DOMAIN_ID = DomainId.class.getName();
    String DOMAIN_STATE = DomainState.class.getName();
    String ASSET = CompileUnit.class.getName();
    
    // ========== 行为注解 ClassName 常量 ==========
    String COMMAND = Command.class.getName();
    String QUERY = Query.class.getName();
    String DOMAIN_METHOD = DomainMethod.class.getName();
    String TRANSITION = Transition.class.getName();
    
    // ========== 事件注解 ClassName 常量 ==========
    String DOMAIN_EVENT = DomainEvent.class.getName();
    String DOMAIN_EVENT_CONSUMER = DomainEventConsumer.class.getName();
    
    // ========== 服务注解 ClassName 常量 ==========
    String DOMAIN_SERVICE = DomainService.class.getName();
    String APPLICATION_SERVICE = ApplicationService.class.getName();
    String BIZ_CAPACITY_SERVICE = BizCapacityService.class.getName();
    String BIZ_CAPACITY_API = BizCapacityApi.class.getName();
    String JOB_PROCESSOR = JobProcessor.class.getName();
    
    // ========== 处理器注解 ClassName 常量 ==========
    String COMMAND_HANDLER = CommandHandler.class.getName();
    String QUERY_HANDLER = QueryHandler.class.getName();
    String EVENT_HANDLER = EventHandler.class.getName();
    String SCHEDULER = Scheduler.class.getName();
    
    // ========== 领域模型注解 Class 常量 ==========
    Class<? extends Annotation> DOMAIN_OBJECT_CLASS = DomainObject.class;
    Class<? extends Annotation> DOMAIN_ID_CLASS = DomainId.class;
    Class<? extends Annotation> DOMAIN_STATE_CLASS = DomainState.class;
    Class<? extends Annotation> ASSET_CLASS = CompileUnit.class;
    
    // ========== 行为注解 Class 常量 ==========
    Class<? extends Annotation> COMMAND_CLASS = Command.class;
    Class<? extends Annotation> QUERY_CLASS = Query.class;
    Class<? extends Annotation> DOMAIN_METHOD_CLASS = DomainMethod.class;
    Class<? extends Annotation> TRANSITION_CLASS = Transition.class;
    
    // ========== 事件注解 Class 常量 ==========
    Class<? extends Annotation> DOMAIN_EVENT_CLASS = DomainEvent.class;
    Class<? extends Annotation> DOMAIN_EVENT_CONSUMER_CLASS = DomainEventConsumer.class;
    
    // ========== 服务注解 Class 常量 ==========
    Class<? extends Annotation> DOMAIN_SERVICE_CLASS = DomainService.class;
    Class<? extends Annotation> APPLICATION_SERVICE_CLASS = ApplicationService.class;
    Class<? extends Annotation> BIZ_CAPACITY_SERVICE_CLASS = BizCapacityService.class;
    Class<? extends Annotation> BIZ_CAPACITY_API_CLASS = BizCapacityApi.class;
    Class<? extends Annotation> JOB_PROCESSOR_CLASS = JobProcessor.class;
    
    // ========== 处理器注解 Class 常量 ==========
    Class<? extends Annotation> SCHEDULER_CLASS = Scheduler.class;
    Class<? extends Annotation> COMMAND_HANDLER_CLASS = CommandHandler.class;
    Class<? extends Annotation> QUERY_HANDLER_CLASS = QueryHandler.class;
    Class<? extends Annotation> EVENT_HANDLER_CLASS = EventHandler.class;

    // ========== Record 级注解常量数组 ==========
    // 适用于 Avro Record 的注解
    String[] RECORD_ANNOTATIONS = new String[]{
            ASSET,
            DOMAIN_OBJECT,
            COMMAND,
            QUERY,
            DOMAIN_EVENT
    };

    // ========== Record 级注解 Class 常量数组 ==========
    Class<? extends Annotation>[] RECORD_ANNOTATION_CLASSES = new Class[]{
            ASSET_CLASS,
            DOMAIN_OBJECT_CLASS,
            COMMAND_CLASS,
            QUERY_CLASS,
            DOMAIN_EVENT_CLASS
    };
    
    // ========== Protocol 级注解常量数组 ==========
    // 适用于 Avro Protocol 的注解
    String[] PROTOCOL_ANNOTATIONS = new String[]{
            BIZ_CAPACITY_API,
            BIZ_CAPACITY_SERVICE,
            DOMAIN_SERVICE,
            APPLICATION_SERVICE,
            JOB_PROCESSOR,
            DOMAIN_EVENT_CONSUMER
    };

    // ========== Protocol 级注解 Class 常量数组 ==========
    Class<? extends Annotation>[] PROTOCOL_ANNOTATION_CLASSES = new Class[]{
            BIZ_CAPACITY_API_CLASS,
            BIZ_CAPACITY_SERVICE_CLASS,
            DOMAIN_SERVICE_CLASS,
            APPLICATION_SERVICE_CLASS,
            JOB_PROCESSOR_CLASS,
            DOMAIN_EVENT_CONSUMER_CLASS
    };
    
    // ========== Field 级注解常量数组 ==========
    // 适用于 Avro Record Field 的注解
    String[] FIELD_ANNOTATIONS = new String[]{
            DOMAIN_ID,
            DOMAIN_STATE
    };

    // ========== Field 级注解 Class 常量数组 ==========
    Class<? extends Annotation>[] FIELD_ANNOTATION_CLASSES = new Class[]{
            DOMAIN_ID_CLASS,
            DOMAIN_STATE_CLASS
    };
    
    // ========== Message 级注解常量数组 ==========
    // 适用于 Avro Protocol Message 的注解
    String[] MESSAGE_ANNOTATIONS = new String[]{
            DOMAIN_METHOD,
            COMMAND_HANDLER,
            QUERY_HANDLER,
            EVENT_HANDLER,
            SCHEDULER,
            TRANSITION
    };

    // ========== Message 级注解 Class 常量数组 ==========
    Class<? extends Annotation>[] MESSAGE_ANNOTATION_CLASSES = new Class[]{
            DOMAIN_METHOD_CLASS,
            COMMAND_HANDLER_CLASS,
            QUERY_HANDLER_CLASS,
            EVENT_HANDLER_CLASS,
            SCHEDULER_CLASS,
            TRANSITION_CLASS
    };

    // ========== Data Field 级注解常量数组 ==========
    String[] DATA_FIELD_ANNOTATIONS = new String[]{
            "com.baomidou.mybatisplus.annotation.TableField",
            "com.baomidou.mybatisplus.annotation.TableId",
            "javax.persistence.Column",
    };
}