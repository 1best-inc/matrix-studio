package io.matrix.llm.skill.event

import dev.langchain4j.observability.api.event.*
import dev.langchain4j.service.tool.ToolExecution
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * 默认技能事件处理器
 */
class DefaultSkillEventHandler : SkillEventHandler {

    private fun logInfo(message: String) {
        val formatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")
        println("${LocalTime.now().format(formatter)}: $message")
    }

    override fun onToolExecution(toolExecution: ToolExecution) {
        logInfo("onToolExecution")
    }

    override fun onAiServiceStarted(event: AiServiceStartedEvent) {
        logInfo("onAiServiceStarted")
    }

    override fun onAiServiceRequestIssued(event: AiServiceRequestIssuedEvent) {
        logInfo("onAiServiceRequestIssued")
    }

    override fun onAiServiceResponseReceived(evt: AiServiceResponseReceivedEvent) {
        logInfo("onAiServiceResponseReceived")
    }

    override fun onAiServiceCompleted(evt: AiServiceCompletedEvent) {
        logInfo("onAiServiceCompleted")
    }

    override fun onAiServiceError(event: AiServiceErrorEvent) {
        logInfo("onAiServiceError")
    }

    override fun onInputGuardrailExecuted(event: InputGuardrailExecutedEvent) {
        logInfo("onInputGuardrailExecuted")
    }

    override fun onOutputGuardrailExecuted(event: OutputGuardrailExecutedEvent) {
        logInfo("onOutputGuardrailExecuted")
    }

    override fun onToolExecuted(event: ToolExecutedEvent) {
        logInfo("onToolExecuted")
    }
}
