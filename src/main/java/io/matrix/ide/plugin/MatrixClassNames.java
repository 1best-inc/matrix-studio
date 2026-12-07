package io.matrix.ide.plugin;

import io.matrix.annotation.*;
import io.matrix.ide.plugin.psi.PsiAnnotationUtil;
import io.matrix.model.MdKind;
import io.matrix.model.file.*;

import java.util.List;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @description 描述
 */
public interface MatrixClassNames {
    String DOMAIN_OBJECT = DomainObject.class.getName();
    String COMMAND_OBJECT = Command.class.getName();
    String DOMAIN_EVENT = DomainEvent.class.getName();
    String DOMAIN_EVENT_CONSUMER = DomainEventConsumer.class.getName();
    String DOMAIN_SERVICE = DomainService.class.getName();
    String APPLICATION_SERVICE = ApplicationService.class.getName();
    String BIZ_CAPACITY_SERVICE = BizCapacityService.class.getName();

    String[] DOMAIN_CLASSES = new String[]{
            APPLICATION_SERVICE,
            DOMAIN_SERVICE,
            DOMAIN_OBJECT,
            DOMAIN_EVENT_CONSUMER,
            DOMAIN_EVENT,
            BIZ_CAPACITY_SERVICE,
    };

    static List<String> ofAnnotation(MdKind mdKind) {
        switch (mdKind) {
            case DOMAIN_OBJECT:
                return PsiAnnotationUtil.toAnnoFqn(MdDomainObject.class);
            case DOMAIN_EVENT:
                return PsiAnnotationUtil.toAnnoFqn(MdDomainEvent.class);
            case DOMAIN_EVENT_CONSUMER:
                return PsiAnnotationUtil.toAnnoFqn(MdDomainEventConsumer.class);
            case DOMAIN_SERVICE:
                return PsiAnnotationUtil.toAnnoFqn(MdDomainService.class);
            case APPLICATION_SERVICE:
                return PsiAnnotationUtil.toAnnoFqn(MdApplicationService.class);
            case BIZ_CAPACITY_SERVICE:
                return PsiAnnotationUtil.toAnnoFqn(MdBizCapacityService.class);
            case COMPILE_UNIT:
                return PsiAnnotationUtil.toAnnoFqn(MdCompileUnit.class);
            case DATA_MODEL:
                return PsiAnnotationUtil.toAnnoFqn(MdDataModel.class);
            default:
                return null;
        }
    }
}
