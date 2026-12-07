package io.matrix.codegen.editor;

import io.matrix.codegen.GeneratedFile;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

public class JavaParserEditorTest {

    @Test
    public void testMaintain_Beautify() {
        JavaParserEditor editor = new JavaParserEditor();
        
        String uglyCode = "package com.example; public class Test { public void method(){System.out.println(\"Hello\");}}";
        GeneratedFile file = GeneratedFile.builder()
                .content(uglyCode)
                .build();
        
        String result = editor.maintain(file, null);
        
        System.out.println("Result code:\n" + result);
        
        Assertions.assertTrue(result.contains("public class Test {"));
        Assertions.assertTrue(result.contains("    public void method() {"));
        Assertions.assertTrue(result.contains("        System.out.println(\"Hello\");"));
    }

    @Test
    public void testMaintain_AddImports() {
        JavaParserEditor editor = new JavaParserEditor();
        
        String code = "package com.example; public class Test {}";
        Set<String> imports = new HashSet<>();
        imports.add("java.util.List");
        imports.add("java.util.ArrayList");
        
        GeneratedFile file = GeneratedFile.builder()
                .content(code)
                .imports(imports)
                .build();
        
        String result = editor.maintain(file, null);
        
        System.out.println("Result code with imports:\n" + result);
        
        Assertions.assertTrue(result.contains("import java.util.List;"));
        Assertions.assertTrue(result.contains("import java.util.ArrayList;"));
    }
}
