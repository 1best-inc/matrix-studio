package io.matrix.llm.skill.event

import dev.langchain4j.observability.api.event.*
import dev.langchain4j.service.tool.ToolExecution

/**
 * 技能事件处理器接口
 */
interface SkillEventHandler {
    
    /**
     * 处理工具执行事件
     */
    fun onToolExecution(toolExecution: ToolExecution)
    
    /**
     * 处理AI服务启动事件
     */
    fun onAiServiceStarted(event: AiServiceStartedEvent)
    
    /**
     * 处理AI服务请求发出事件
     */
    fun onAiServiceRequestIssued(event: AiServiceRequestIssuedEvent)
    
    /**
     * 处理AI服务响应接收事件
     */
    fun onAiServiceResponseReceived(event: AiServiceResponseReceivedEvent)
    
    /**
     * 处理AI服务完成事件
     */
    fun onAiServiceCompleted(event: AiServiceCompletedEvent)
    
    /**
     * 处理AI服务错误事件
     */
    fun onAiServiceError(event: AiServiceErrorEvent)
    
    /**
     * 处理输入护栏执行事件
     */
    fun onInputGuardrailExecuted(event: InputGuardrailExecutedEvent)
    
    /**
     * 处理输出护栏执行事件
     */
    fun onOutputGuardrailExecuted(event: OutputGuardrailExecutedEvent)
    
    /**
     * 处理工具执行事件
     */
    fun onToolExecuted(event: ToolExecutedEvent)

}
