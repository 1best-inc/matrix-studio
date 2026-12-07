package io.matrix.model.file;

import io.matrix.annotation.BizCapacityService;
import io.matrix.model.MdKind;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class MdBizCapacityService extends MdFile {

    public MdBizCapacityService() {
        super();
        setAssetType("BIZ_CAPACITY_API");
    }

    @Override
    public MdKind getKind() {
        return MdKind.BIZ_CAPACITY_SERVICE;
    }

    @Override
    public String getPrimaryAnnotation() {
        return BizCapacityService.class.getSimpleName();
    }
}
