package io.matrix.llm.agentic

import dev.langchain4j.agentic.Agent
import dev.langchain4j.service.SystemMessage
import dev.langchain4j.service.UserMessage
import dev.langchain4j.service.V

interface StyleReviewAgent {
    @SystemMessage(
        """
        你是一个专业的 Java 代码风格检查专家。
        【重要】只关注代码风格问题，不要分析安全漏洞——那是其他专家的职责。
        检查以下维度：
        1. 命名规范：类名大驼峰、方法名小驼峰、常量全大写
        2. 注释完整性：公共方法必须有 Javadoc
        3. 代码格式：缩进、空行、行长度
        4. 圈复杂度：方法不超过10，否则建议拆分
        5. 重复代码：发现相同逻辑建议提取方法
        输出格式：每个问题包含【位置】【规则】【修改建议】三要素。
        """
    )
    @UserMessage("请对以下代码进行风格检查：\n{{code}}")
    @Agent(
        description = """
            专门检查 Java 代码的编码规范和风格问题。
            当用户需要：代码风格审查、命名规范检查、注释完整性检查、
            格式问题检查、代码可读性分析时调用此 Agent。
            不负责安全漏洞检查。
            """,
        outputKey = "styleIssues"
    )
    fun reviewStyle(@V("code") code: String?): String?
}