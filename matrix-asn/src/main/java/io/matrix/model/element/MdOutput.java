package io.matrix.model.element;

import io.matrix.model.MdKind;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
public class MdOutput extends MdParameter {
    public MdOutput() {
        setName("result");
    }

    @Override
    public MdKind getKind() {
        return MdKind.METHOD_PARAM_OUTPUT;
    }

    public String getTypePresentableText() {
        return getTypeInfo() != null ? getTypeInfo().getPresentableText() : "void";
    }
}
