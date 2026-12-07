package io.matrix.idl.parser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 测试 MdModelParser.validate() 方法
 */
public class MdModelParserValidateTest {

    @Test
    @DisplayName("测试从文件读取IDL并校验 - 有效IDL")
    public void testValidateFromFile_ValidIdl() throws IOException {
        MdModelParser parser = new MdModelParser();
        
        Path validIdlFile = Paths.get("matrix-idl/src/test/resources/Order.avdl");
        
        if (Files.exists(validIdlFile)) {
            String content = Files.readString(validIdlFile);
            ValidateResult result = parser.validate(content);
            
            assertTrue(result.isValid(), "有效IDL文件应该校验通过");
            assertEquals(0, result.getErrors().size());
            System.out.println("✓ 有效IDL文件校验通过: " + result.getMessage());
        } else {
            System.out.println("⚠ 测试文件不存在: " + validIdlFile.toAbsolutePath());
        }
    }

    @Test
    @DisplayName("测试从文件读取IDL并校验 - 无效IDL")
    public void testValidateFromFile_InvalidIdl(@TempDir Path tempDir) throws IOException {
        MdModelParser parser = new MdModelParser();
        
        Path invalidIdlFile = tempDir.resolve("invalid.avdl");
        String invalidContent = 
            "@namespace(\"io.matrix.test\")\n" +
            "protocol TestProtocol {\n" +
            "  record TestRecord {\n" +
            "    string name;\n" +
            "    int age\n" +
            "  }\n" +
            "}";
        
        Files.writeString(invalidIdlFile, invalidContent);
        
        String content = Files.readString(invalidIdlFile);
        ValidateResult result = parser.validate(content);
        
        assertFalse(result.isValid(), "无效IDL文件应该校验失败");
        assertEquals(1, result.getErrors().size());
        System.out.println("✓ 无效IDL文件校验失败: " + result.getMessage());
    }

    @Test
    @DisplayName("测试单个有效IDL段落")
    public void testValidateSingleValidSegment() {
        MdModelParser parser = new MdModelParser();
        
        String validIdl = 
            "@namespace(\"io.matrix.test\")\n" +
            "protocol TestProtocol {\n" +
            "  record TestRecord {\n" +
            "    string name;\n" +
            "    int age;\n" +
            "  }\n" +
            "}";
        
        ValidateResult result = parser.validate(validIdl);
        
        assertTrue(result.isValid(), "单个有效IDL段落应该校验通过");
        assertEquals("语法校验通过", result.getMessage());
        assertEquals(0, result.getErrors().size());
        System.out.println("✓ 单个有效IDL段落校验通过");
    }

    @Test
    @DisplayName("测试多个有效IDL段落（用---分隔）")
    public void testValidateMultipleValidSegments() {
        MdModelParser parser = new MdModelParser();
        
        String multiSegmentIdl = 
            "@namespace(\"io.matrix.test1\")\n" +
            "protocol Protocol1 {\n" +
            "  record Record1 {\n" +
            "    string id;\n" +
            "  }\n" +
            "}\n" +
            "---\n" +
            "@namespace(\"io.matrix.test2\")\n" +
            "protocol Protocol2 {\n" +
            "  record Record2 {\n" +
            "    int value;\n" +
            "  }\n" +
            "}";
        
        ValidateResult result = parser.validate(multiSegmentIdl);
        
        assertTrue(result.isValid(), "多个有效IDL段落应该校验通过");
        assertEquals(0, result.getErrors().size());
        System.out.println("✓ 多个有效IDL段落校验通过");
    }

    @Test
    @DisplayName("测试包含多个无效段落的多段IDL（收集所有错误）")
    public void testValidateMultipleInvalidSegments() {
        MdModelParser parser = new MdModelParser();
        
        String mixedIdl = 
            "@namespace(\"io.matrix.test1\")\n" +
            "protocol Protocol1 {\n" +
            "  record Record1 {\n" +
            "    string id\n" +  // 缺少分号
            "  }\n" +
            "}\n" +
            "---\n" +
            "@namespace(\"io.matrix.test2\")\n" +
            "protocol Protocol2 {\n" +
            "  record Record2 {\n" +
            "    int value\n" +  // 缺少分号
            "  }\n" +
            "}";
        
        ValidateResult result = parser.validate(mixedIdl);
        
        assertFalse(result.isValid(), "包含多个无效段落的多段IDL应该校验失败");
        assertEquals(2, result.getErrors().size(), "应该收集到2个错误");
        
        List<String> errors = result.getErrors();
        assertTrue(errors.get(0).contains("第 1 段"), "第一个错误应该在第1段");
        assertTrue(errors.get(1).contains("第 2 段"), "第二个错误应该在第2段");
        
        System.out.println("✓ 收集到多个错误: " + result.getErrors().size() + " 个");
        System.out.println("  错误详情: " + result.getErrorSummary());
    }

    @Test
    @DisplayName("测试空内容")
    public void testValidateEmptyContent() {
        MdModelParser parser = new MdModelParser();
        
        ValidateResult result = parser.validate("");
        assertFalse(result.isValid(), "空内容应该校验失败");
        assertEquals("IDL内容不能为空", result.getMessage());
        assertEquals(1, result.getErrors().size());
        
        result = parser.validate("   ");
        assertFalse(result.isValid(), "空白内容应该校验失败");
        
        System.out.println("✓ 空内容校验失败");
    }

    @Test
    @DisplayName("测试仅包含分隔符的内容")
    public void testValidateOnlySeparators() {
        MdModelParser parser = new MdModelParser();
        
        String content = "---\n---\n---";
        ValidateResult result = parser.validate(content);
        
        assertTrue(result.isValid(), "仅包含分隔符的内容应该校验通过");
        assertEquals(0, result.getErrors().size());
        System.out.println("✓ 仅包含分隔符的内容校验通过");
    }

    @Test
    @DisplayName("测试包含注释和空行的有效IDL")
    public void testValidateWithCommentsAndEmptyLines() {
        MdModelParser parser = new MdModelParser();
        
        String idlWithComments = 
            "// 这是一个测试协议\n" +
            "/* 多行注释\n" +
            "   测试IDL */\n" +
            "@namespace(\"io.matrix.test\")\n" +
            "\n" +
            "protocol TestProtocol {\n" +
            "  // 测试记录\n" +
            "  record TestRecord {\n" +
            "    string name;\n" +
            "    \n" +
            "    int age;\n" +
            "  }\n" +
            "}";
        
        ValidateResult result = parser.validate(idlWithComments);
        
        assertTrue(result.isValid(), "包含注释和空行的有效IDL应该校验通过");
        assertEquals(0, result.getErrors().size());
        System.out.println("✓ 包含注释和空行的有效IDL校验通过");
    }

    @Test
    @DisplayName("测试ValidateResult toString方法")
    public void testValidateResultToString() {
        ValidateResult successResult = ValidateResult.success();
        assertEquals("[VALID] 语法校验通过", successResult.toString());
        
        ValidateResult failureResult = ValidateResult.failure("测试错误");
        assertTrue(failureResult.toString().contains("[INVALID]"));
        assertTrue(failureResult.toString().contains("错误数: 1"));
        
        System.out.println("✓ ValidateResult.toString() 测试通过");
    }

    @Test
    @DisplayName("测试错误汇总方法")
    public void testErrorSummary() {
        ValidateResult result = ValidateResult.failure(List.of("错误1", "错误2"));
        
        String summary = result.getErrorSummary();
        assertTrue(summary.contains("错误1"), "应该包含第一个错误");
        assertTrue(summary.contains("错误2"), "应该包含第二个错误");
        
        System.out.println("✓ 错误汇总测试通过");
        System.out.println("  汇总: " + summary);
    }
}
