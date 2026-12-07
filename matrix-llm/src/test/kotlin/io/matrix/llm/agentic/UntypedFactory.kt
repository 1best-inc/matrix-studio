package io.matrix.llm.agentic

import dev.langchain4j.agentic.AgenticServices
import dev.langchain4j.agentic.UntypedAgent
import dev.langchain4j.agentic.supervisor.SupervisorAgent
import dev.langchain4j.agentic.supervisor.SupervisorResponseStrategy
import dev.langchain4j.model.chat.ChatModel

object UntypedFactory {
    fun styleReviewAgent(model: ChatModel?): UntypedAgent? {
        return AgenticServices.agentBuilder()
            .chatModel(model)
            .description("""
                专门检查 Java 代码的编码规范和风格问题。
                当用户需要：代码风格审查、命名规范检查、注释完整性检查、
                格式问题检查、代码可读性分析时调用此 Agent。
                不负责安全漏洞检查。
            """)
            .outputKey("styleIssues")
            .systemMessage("""
                你是一个专业的 Java 代码风格检查专家。
                【重要】只关注代码风格问题，不要分析安全漏洞——那是其他专家的职责。
                检查以下维度：
                1. 命名规范：类名大驼峰、方法名小驼峰、常量全大写
                2. 注释完整性：公共方法必须有 Javadoc
                3. 代码格式：缩进、空行、行长度
                4. 圈复杂度：方法不超过10，否则建议拆分
                5. 重复代码：发现相同逻辑建议提取方法
                输出格式：每个问题包含【位置】【规则】【修改建议】三要素。
            """)
            .inputKey(String::class.java, "code")
            .userMessage("请对以下代码进行风格检查：\n{{code}}")
            .build()
    }

    fun securityScanAgent(model: ChatModel?): UntypedAgent? {
        return AgenticServices.agentBuilder()
            .chatModel(model)
            .systemMessage("""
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
        """.trimIndent())
            .userMessage("请对以下代码进行安全漏洞扫描：\n{{code}}")
            .inputKey(String::class.java, "code")
            // 可以在这里添加 @Tool 工具，如果有的话：.tools(new SomeTool())
            .build()
    }

    fun reviewReportAgent(model: ChatModel?): UntypedAgent? {
        return AgenticServices.agentBuilder()
            .chatModel(model)
            .systemMessage("""
            你是一个技术文档专家，负责将代码检查结果整理成结构化的 Review 报告。
            报告要求：
            1. 按严重程度排序（高风险安全问题 > 中风险 > 风格问题 > 建议）
            2. 每个问题附上修改前/修改后的代码示例
            3. 最后给出整体评分（0-100分）和总结建议
            4. 语言简洁专业，每个问题描述不超过3行
        """.trimIndent())
            .userMessage("""
            请根据以下检查结果生成 Review 报告：
            === 代码风格问题 ===
            {{styleIssues}}
            === 安全漏洞 ===
            {{securityRisks}}
            请生成完整的 Review 报告。
        """.trimIndent())
            .inputKey(String::class.java, "styleIssues")
            .inputKey(String::class.java, "securityRisks")
            // 如果你的 prompt 里用到了工具，可以在这里加 .tools(...)
            .build()
    }

    fun codeReviewSupervisor(
        largeModel: ChatModel?,
        styleAgent: UntypedAgent?,
        securityAgent: UntypedAgent?,
        reportAgent: UntypedAgent?
    ): SupervisorAgent? {
        return AgenticServices.supervisorBuilder()
            .chatModel(largeModel)
            .subAgents(styleAgent, securityAgent, reportAgent)
            .supervisorContext(
                """
                你是一个代码 Review 协调专家，负责调度专业的子 Agent 完成代码审查任务。
                
                协调规则：
                1. 全面 Review 请求 → 先并行调用"风格检查 Agent"和"安全扫描 Agent"，
                   等两者都完成后，再调用"报告生成 Agent"汇总结果
                2. 只要安全检查 → 只调用"安全扫描 Agent"，再调用"报告生成 Agent"
                3. 只要风格检查 → 只调用"风格检查 Agent"，再调用"报告生成 Agent"
                4. 不需要你自己分析代码，你的职责是协调和汇总
                
                注意：报告生成 Agent 依赖前两个 Agent 的结果，必须最后调用。
                """
            ).responseStrategy(SupervisorResponseStrategy.SUMMARY)
            .build()
    }
}