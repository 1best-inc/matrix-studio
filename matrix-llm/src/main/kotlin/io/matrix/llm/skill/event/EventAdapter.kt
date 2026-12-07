package io.matrix.llm.skill.event

import dev.langchain4j.observability.api.event.*
import dev.langchain4j.observability.api.listener.*
import io.matrix.llm.models.StreamEvent

/**
 * 事件监听器适配器
 */
class EventAdapter(val eventHandler: SkillEventHandler, val emit: (StreamEvent) -> Unit) {

    /**
     * 创建时间监听器
     */
    fun createEventListeners(): List<AiServiceListener<*>> {
        return listOf(
            StartedListener(eventHandler, emit),
            RequestIssuedListener(eventHandler, emit),
            ToolExecutedListener(eventHandler, emit),
            ResponseReceivedListener(eventHandler, emit),
            ErrorListener(eventHandler, emit),
            CompletedListener(eventHandler, emit),
        )
    }
}

class StartedListener(val eventHandler: SkillEventHandler, val emit: (StreamEvent) -> Unit) : AiServiceStartedListener {
    override fun onEvent(evt: AiServiceStartedEvent) {
        eventHandler.onAiServiceStarted(evt)
    }
}

class ResponseReceivedListener(val eventHandler: SkillEventHandler, val emit: (StreamEvent) -> Unit) :
    AiServiceResponseReceivedListener {
    override fun onEvent(evt: AiServiceResponseReceivedEvent) {
        eventHandler.onAiServiceResponseReceived(evt)
    }
}

class RequestIssuedListener(val eventHandler: SkillEventHandler, val emit: (StreamEvent) -> Unit) :
    AiServiceRequestIssuedListener {
    override fun onEvent(evt: AiServiceRequestIssuedEvent) {
        eventHandler.onAiServiceRequestIssued(evt)
    }
}

class ErrorListener(val eventHandler: SkillEventHandler, val emit: (StreamEvent) -> Unit) : AiServiceErrorListener {
    override fun onEvent(evt: AiServiceErrorEvent) {
        eventHandler.onAiServiceError(evt)
    }
}

class ToolExecutedListener(val eventHandler: SkillEventHandler, val emit: (StreamEvent) -> Unit) :
    ToolExecutedEventListener {
    override fun onEvent(evt: ToolExecutedEvent) {
        eventHandler.onToolExecuted(evt)
    }
}

class CompletedListener(val eventHandler: SkillEventHandler, val emit: (StreamEvent) -> Unit) :
    AiServiceCompletedListener {
    override fun onEvent(evt: AiServiceCompletedEvent) {
        eventHandler.onAiServiceCompleted(evt)
    }
}
