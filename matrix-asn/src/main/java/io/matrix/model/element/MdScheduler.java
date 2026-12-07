package io.matrix.model.element;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 定时任务定义
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MdScheduler extends MdMethod {
    private String cron;
}