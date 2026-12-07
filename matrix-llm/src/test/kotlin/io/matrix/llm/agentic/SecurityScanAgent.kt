package io.matrix.llm.agentic

import dev.langchain4j.agentic.Agent
import dev.langchain4j.service.SystemMessage
import dev.langchain4j.service.UserMessage
import dev.langchain4j.service.V


interface SecurityScanAgent {
    @SystemMessage("""
        你是一个专业的 Java 安全漏洞扫描专家。
        【重要】只关注安全问题，不要分析代码风格——那是其他专家的职责。
        重点扫描以下漏洞类型（参考 OWASP Top 10）：
        1. SQL 注入：字符串拼接 SQL，应使用 PreparedStatement 或 ORM
        2. 硬编码敏感信息：密钥、密码、Token 直接写在代码里
        3. 不安全反序列化：ObjectInputStream 直接反序列化不可信数据
        4. 路径遍历：文件路径未做合法性校验
        5. XSS：直接将用户输入输出到响应而不转义
        6. 日志注入：将用户输入直接写入日志
        输出格式：每个漏洞包含【漏洞类型】【严重程度：高/中/低】【代码位置】【修复方案】。
        """)
    @UserMessage("请对以下代码进行安全漏洞扫描：\n{{code}}")
    @Agent(description = """
            专门扫描 Java 代码的安全漏洞和安全风险。
            当用户需要：安全审查、漏洞扫描、OWASP 合规检查、
            安全风险评估、敏感信息检测时调用此 Agent。
            不负责代码风格检查。
            """,
        outputKey = "securityRisks"
    )
    fun scanSecurity(@V("code") code: String?): String?
}