package io.matrix.llm.agentic

import dev.langchain4j.agentic.Agent
import dev.langchain4j.service.SystemMessage
import dev.langchain4j.service.UserMessage
import dev.langchain4j.service.V

interface ReviewReportAgent {
    @SystemMessage(
        """
        你是一个技术文档专家，负责将代码检查结果整理成结构化的 Review 报告。
        报告要求：
        1. 按严重程度排序（高风险安全问题 > 中风险 > 风格问题 > 建议）
        2. 每个问题附上修改前/修改后的代码示例
        3. 最后给出整体评分（0-100分）和总结建议
        4. 语言简洁专业，每个问题描述不超过3行
        """
    )
    @UserMessage(
        """
        请根据以下检查结果生成 Review 报告：
        === 代码风格问题 ===
        {{styleIssues}}
        === 安全漏洞 ===
        {{securityRisks}}
        请生成完整的 Review 报告。
        """
    )
    @Agent(
        description = """
            综合代码风格问题和安全漏洞，生成最终的 Review 报告。
            必须在风格检查和安全扫描都完成后才能调用。
            """,
        outputKey = "reviewReport"
    )
    fun generateReport(@V("styleIssues") styleIssues: String?, @V("securityRisks") securityRisks: String?): String?
}