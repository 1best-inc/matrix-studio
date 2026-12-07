package io.matrix.llm.agentic

import dev.langchain4j.agentic.AgenticServices
import dev.langchain4j.agentic.supervisor.SupervisorAgent
import dev.langchain4j.agentic.supervisor.SupervisorResponseStrategy
import dev.langchain4j.model.chat.ChatModel

object AgenticFactory {
    fun styleReviewAgent(
        model: ChatModel?
    ): StyleReviewAgent? {
        return AgenticServices
            .agentBuilder<StyleReviewAgent?>(StyleReviewAgent::class.java)
            .chatModel(model)
            .build()
    }

    fun securityScanAgent(model: ChatModel?): SecurityScanAgent? {
        return AgenticServices
            .agentBuilder<SecurityScanAgent?>(SecurityScanAgent::class.java)
            .chatModel(model)
            .build()
    }

    fun reviewReportAgent(model: ChatModel?): ReviewReportAgent? {
        return AgenticServices
            .agentBuilder<ReviewReportAgent?>(ReviewReportAgent::class.java)
            .chatModel(model)
            .build()
    }

    fun codeReviewSupervisor(
        largeModel: ChatModel?,
        styleAgent: StyleReviewAgent?,
        securityAgent: SecurityScanAgent?,
        reportAgent: ReviewReportAgent?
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