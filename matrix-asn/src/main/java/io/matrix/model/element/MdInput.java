package io.matrix.model.element;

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
public class MdInput extends MdParameter {
    private boolean required;

    @Override
    public MdKind getKind() {
        return MdKind.METHOD_PARAM_INPUT;
    }

    public String getTypePresentableText() {
        return getTypeInfo() != null ? getTypeInfo().getPresentableText() : "";
    }
}
