package io.matrix.model.element;

import lombok.Data;

/**
 * 状态转换项模型
 */
@Data
public class MdTransition {
    // 起始状态
    private String from;
    
    // 目标状态
    private String to;
    
    // 描述
    private String description;
    
    // 事件名称
    private String eventName;
}