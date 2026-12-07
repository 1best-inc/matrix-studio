package io.matrix.parse.convert;

import io.matrix.annotation.MatrixAnnotations;
import io.matrix.model.file.MdJobProcessor;

public class JobProcessorRule extends FileParsingRule<MdJobProcessor> {

    public JobProcessorRule() {
        super(MdJobProcessor.class, MatrixAnnotations.JOB_PROCESSOR_CLASS.getSimpleName());
    }
}