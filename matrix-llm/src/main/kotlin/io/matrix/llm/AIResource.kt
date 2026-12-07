package io.matrix.llm

import dev.langchain4j.model.chat.ChatModel
import dev.langchain4j.model.chat.StreamingChatModel
import dev.langchain4j.model.chat.response.StreamingHandle
import io.matrix.llm.models.State
import io.matrix.llm.models.StreamEvent
import io.matrix.llm.tools.ToolCommand
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.atomic.AtomicReference

/**
 * AI资源接口，所有AI资源的基础接口
 */
interface AIResource {
    /** 资源名称 */
    val name: String

    /** 资源类型 */
    val type: String

    /** 资源描述 */
    val description: String?

    /** 资源头部 */
    val headers: Map<String, List<String>> get() = emptyMap()

    /** 是否作为斜杠命令 */
    val asSlashCommand: Boolean get() = true

    /** 处理用户输入 */
    fun processContent(input: String) = input

    /** 输出格式 */
    val outputFormat: String
        get() = "json_object"

    /** 获取单个头部 */
    fun getHeader(key: String): String? {
        return headers[key]?.firstOrNull()
    }

    /** 获取头部 */
    fun getMultiHeader(key: String): List<String>? {
        return headers[key]
    }
}

/**
 * AI执行器接口，用于执行AI资源
 * @param P 参数类型
 * @param R 资源类型
 */
interface AIExecutor<R : AIResource> {
    /** 资源类型 */
    val resourceType: String

    /**
     * 执行资源
     * @param chatModel 聊天模型
     * @param params 执行参数
     * @return 事件流
     */
    fun execute(resource: R, params: AIExecutionParams): Flow<StreamEvent>
}

/**
 * AI执行参数抽象类，所有执行参数的基础类
 */
data class AIExecutionParams(
    val resourceName: String,
    var arguments: String,
    val chatModel: ChatModel? = null,
    val streamingChatModel: StreamingChatModel? = null,
    var systemMessage: String = "",
    val customTools: List<ToolCommand<*, *>> = emptyList(),
    val customPrompt: String? = null,
    val initialState: State = State(mapOf("input" to arguments)),
    val retryCount: Int = 3,
    val timeout: Long = 600_000,
    val handleRef: AtomicReference<StreamingHandle>? = null,
    val sessionId: String? = null
) {
    init {
        require(chatModel != null || streamingChatModel != null) {
            "At least one of chatModel or streamingChatModel must be provided"
        }
    }

    fun isStreaming() = streamingChatModel != null

    fun acquireHandle(handle: StreamingHandle) {
        handleRef?.set(handle)
    }

    fun releaseHandle() {
        handleRef?.set(null)
    }

    /**
     * 获取有效的 sessionId，如果为 null 则返回默认值 "matrix-default"
     * 所有需要使用 sessionId 的地方都应该调用此方法，确保逻辑统一
     */
    fun resolveSessionId(): String = sessionId ?: "default"

    fun toolResult(stateKey: String, result: Any) {

    }
}
