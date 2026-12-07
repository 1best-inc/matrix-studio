package io.matrix.idl.parser;

import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 测试 IDL 校验功能的运行器
 */
public class ValidateTestRunner {
    
    public static void main(String[] args) {
        System.out.println("=== IDL 语法校验测试 ===");
        
        try {
            MdModelParser parser = new MdModelParser();
            
            // 测试1: 验证有效IDL
            System.out.println("\n--- 测试1: 验证有效IDL文件 ---");
            String validIdl = Files.readString(Paths.get("matrix-idl/src/test/resources/Invoice.avdl"));
            ValidateResult result = parser.validate(validIdl);
            System.out.println("结果: " + (result.isValid() ? "✓ 校验通过" : "✗ 校验失败"));
            System.out.println("消息: " + result.getMessage());
            if (!result.isValid()) {
                System.out.println("错误列表:");
                for (String error : result.getErrors()) {
                    System.out.println("  - " + error);
                }
            }
            
            // 测试2: 验证无效IDL（缺少分号）
            System.out.println("\n--- 测试2: 验证无效IDL（缺少分号） ---");
            String invalidIdl = 
                "@namespace(\"io.matrix.test\")\n" +
                "protocol TestProtocol {\n" +
                "  record TestRecord {\n" +
                "    string name;\n" +
                "    int age\n" +  // 缺少分号
                "  }\n" +
                "}";
            result = parser.validate(invalidIdl);
            System.out.println("结果: " + (result.isValid() ? "✓ 校验通过" : "✗ 校验失败"));
            System.out.println("消息: " + result.getMessage());
            if (!result.isValid()) {
                System.out.println("错误列表:");
                for (String error : result.getErrors()) {
                    System.out.println("  - " + error);
                }
            }
            
            // 测试3: 验证多段IDL（包含多个错误）
            System.out.println("\n--- 测试3: 验证多段IDL（包含多个错误） ---");
            String multiSegmentIdl = 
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
            result = parser.validate(multiSegmentIdl);
            System.out.println("结果: " + (result.isValid() ? "✓ 校验通过" : "✗ 校验失败"));
            System.out.println("消息: " + result.getMessage());
            if (!result.isValid()) {
                System.out.println("错误列表:");
                for (String error : result.getErrors()) {
                    System.out.println("  - " + error);
                }
            }
            
            // 测试4: 验证空内容
            System.out.println("\n--- 测试4: 验证空内容 ---");
            result = parser.validate("");
            System.out.println("结果: " + (result.isValid() ? "✓ 校验通过" : "✗ 校验失败"));
            System.out.println("消息: " + result.getMessage());
            
            System.out.println("\n=== 所有测试完成 ===");
            
        } catch (Exception e) {
            System.err.println("测试异常: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
