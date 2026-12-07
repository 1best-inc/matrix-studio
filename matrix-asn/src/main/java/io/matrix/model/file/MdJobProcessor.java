package io.matrix.model.file;

import io.matrix.annotation.JobProcessor;
import io.matrix.model.MdKind;
import io.matrix.model.element.MdScheduler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 定时任务处理器
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class MdJobProcessor extends MdFile {
    private List<MdScheduler> tasks = new ArrayList<>();

    public MdJobProcessor() {
        super();
        setAssetType("JOB_PROCESSOR");
    }

    @Override
    public MdKind getKind() {
        return MdKind.JOB_PROCESSOR;
    }

    @Override
    public String getPrimaryAnnotation() {
        return JobProcessor.class.getSimpleName();
    }
}