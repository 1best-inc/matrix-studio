package io.matrix.model.element;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * MDL事件处理器模型
 * 用于表示领域模型中的事件处理逻辑
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class MdCommandHandler extends MdMethod {
    private MdTransition transition;
}