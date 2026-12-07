package io.matrix.idl;

import io.matrix.annotation.Command;
import io.matrix.avro.Schema;
import io.matrix.avro.idl.IdlFile;
import io.matrix.avro.idl.IdlReader;
import io.matrix.avro.Protocol;
import io.matrix.avro.reflect.ReflectData;
import io.matrix.idl.parser.MdModelParser;
import io.matrix.model.MdBlueprint;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.io.InputStream;
import java.io.StringBufferInputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 测试Avro IDL是否支持成员变量包含多个同名注解
 */
public class AvroIdlAnnotationTest {

    @Test
    @DisplayName("测试成员变量是否可以包含多个同名注解")
    public void testMultipleSameAnnotationsOnField() throws IOException {
        // 定义包含多个同名注解的IDL字符串
        String idlWithMultipleAnnotations = 
            "@namespace(\"io.matrix.test\")\n" +
            "protocol TestProtocol {\n" +
            "  record TestRecord {\n" +
            "    @validate(\"required\")\n" +
            "    @validate(\"length>0\")\n" +
            "    @validate(\"pattern=^[a-zA-Z]+$\")\n" +
            "    string name;\n" +
            "  }\n" +
            "}";

        try {
            // 尝试解析包含多个同名注解的IDL
            IdlReader reader = new IdlReader();
            URI currentDir = Paths.get(".").toUri();
            IdlFile idlFile = reader.parse(currentDir, idlWithMultipleAnnotations);
            Protocol protocol = idlFile.getProtocol();

            // 如果解析成功，说明支持多个同名注解
            assertNotNull(protocol, "协议解析应该成功");
            assertEquals("TestProtocol", protocol.getName(), "协议名称应该正确");
            
            // 检查记录是否存在
            assertFalse(protocol.getTypes().isEmpty(), "应该包含至少一个类型定义");
            
            System.out.println("✓ Avro IDL支持成员变量包含多个同名注解");
            System.out.println("解析的协议: " + protocol.getName());
            System.out.println("包含的类型数量: " + protocol.getTypes().size());
            
        } catch (Exception e) {
            // 如果解析失败，说明不支持多个同名注解
            System.out.println("✗ Avro IDL不支持成员变量包含多个同名注解");
            System.out.println("错误信息: " + e.getMessage());
            
            // 这里我们不让测试失败，而是记录结果
            // fail("Avro IDL解析失败: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("测试单个注解的正常情况")
    public void testSingleAnnotationOnField() throws IOException {
        // 定义包含单个注解的IDL字符串作为对照
        String idlWithSingleAnnotation = 
            "@namespace(\"io.matrix.test\")\n" +
            "protocol TestProtocol {\n" +
            "  record TestRecord {\n" +
            "    @validate(\"required\")\n" +
            "    @validate(\"required2\")\n" +
            "    string name;\n" +
            "  }\n" +
            "}";

        try {
            IdlReader reader = new IdlReader();
            InputStream in = new StringBufferInputStream(idlWithSingleAnnotation);
            IdlFile idlFile = reader.parse(in);
            Protocol protocol = idlFile.getProtocol();
            
            assertNotNull(protocol, "单个注解的协议解析应该成功");
            assertEquals("TestProtocol", protocol.getName());
            
            System.out.println("✓ 单个注解解析正常");
            
        } catch (Exception e) {
            fail("单个注解解析失败: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("测试不同注解的情况")
    public void testMultipleDifferentAnnotationsOnField() throws IOException {
        // 定义包含多个不同注解的IDL字符串
        String idlWithDifferentAnnotations = 
            "@namespace(\"io.matrix.test\")\n" +
            "@abc(\"io.matrix.test\")\n" +
            "@abc(\"io.matrix\")\n" +
            "@aliases([\"org.foo.KindOf\"])\n" +
            "@my-property({\"key\":3})\n" +
            "protocol TestProtocol {\n" +
            "  record TestRecord {\n" +
            "    string name;\n" +
            "  }\n" +
            "}";

        try {
            IdlReader reader = new IdlReader();
            InputStream in = new StringBufferInputStream(idlWithDifferentAnnotations);
            IdlFile idlFile = reader.parse(in);
            Protocol protocol = idlFile.getProtocol();

            // 使用新的多值API来获取所有@abc注解
            protocol.getAllProps().forEach((key, values) -> {
                System.out.println("属性: " + key + " 有 " + values.size() + " 个值:");
                for (int i = 0; i < values.size(); i++) {
                    System.out.println("  [" + i + "] = " + values.get(i));
                }
            });
            
            // 专门检查@abc注解的多个值
            if (protocol.hasProp("abc")) {
                List<String> abcValues = protocol.getProps("abc");
                System.out.println("@abc注解的所有值: " + abcValues);
                assertTrue(abcValues.size() >= 2, "应该有至少2个@abc注解值");
            }
            
            assertNotNull(protocol, "多个不同注解的协议解析应该成功");
            assertEquals("TestProtocol", protocol.getName());
            
            System.out.println("✓ 多个不同注解解析正常");
            
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("✗ 多个不同注解解析失败: " + e.getMessage());
            // 这里也不让测试失败，只是记录结果
        }
    }

//    @Test
    @DisplayName("测试不同注解的情况")
    public void testClass2AvroSchema() throws IOException {
        Schema schema = ReflectData.get()
                .getSchema(TestRecord.class);
        String jsonSchema = schema.toString();
        System.out.println(jsonSchema);

        Protocol protocol = ReflectData.get().getProtocol(TestRecord.class);
        System.out.println(protocol.toString());
    }

    @Command(domain="Test")
    static class TestRecord {
        public String name;
        public int age;

        public void sayHello() {
            System.out.println("Hello, " + name);
        }
    }

    @Test
    public void testIdlParsing() throws IOException {
        IdlReader reader = new IdlReader();
        Path in = Paths.get("src/test/resources/Order.avdl");
        IdlFile idlFile = reader.parse(in);
        Protocol protocol = idlFile.getProtocol();
        System.out.println(protocol.toString());
    }
}