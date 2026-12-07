package io.matrix.codegen.editor;

import io.matrix.codegen.CodeEditor;
import io.matrix.codegen.GeneratedFile;
import io.matrix.codegen.CodeAccess;

public class PlainTextEditor implements CodeEditor {

    @Override
    public String maintain(GeneratedFile file, CodeAccess writer) {
        // 纯文本通常不支持复杂的维护逻辑，直接覆盖或追加
        return generate(file);
    }
}
