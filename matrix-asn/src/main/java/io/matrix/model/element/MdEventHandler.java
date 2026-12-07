package io.matrix.model.element;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * MDL事件处理器模型
 * 用于表示领域模型中的事件处理逻辑
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class MdEventHandler extends MdMethod {
    // 事件名称
    private String eventName;

    // 事件源（可选）
    private String source;
}