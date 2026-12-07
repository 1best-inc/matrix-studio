package io.matrix.model.file;

import io.matrix.annotation.ApplicationService;
import io.matrix.model.MdKind;
import io.matrix.model.element.MdEventHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class MdApplicationService extends MdFile {
    private List<MdEventHandler> eventHandlers;

    public MdApplicationService() {
        super();
        setAssetType("APPLICATION_SERVICE");
    }

    @Override
    public MdKind getKind() {
        return MdKind.APPLICATION_SERVICE;
    }

    @Override
    public String getPrimaryAnnotation() {
        return ApplicationService.class.getSimpleName();
    }
}
