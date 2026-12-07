package io.matrix.llm.models

import dev.langchain4j.data.message.AiMessage
import dev.langchain4j.data.message.UserMessage
import dev.langchain4j.model.openai.internal.chat.Message
import io.matrix.llm.graph.FileChannel
import kotlinx.serialization.Serializable
import org.bsc.langgraph4j.langchain4j.serializer.std.AiMessageSerializer
import org.bsc.langgraph4j.langchain4j.serializer.std.UserMessageSerializer
import org.bsc.langgraph4j.prebuilt.MessagesState
import org.bsc.langgraph4j.serializer.StateSerializer
import org.bsc.langgraph4j.serializer.std.ObjectStreamStateSerializer
import org.bsc.langgraph4j.state.Channel

@Serializable
data class SubAgent(
    val resourceName: String,
    val name: String,
    val description: String,
    val inputKey: String,
    val outputKey: String,
    val tools: List<String>
) {
    init {
        require(name.isNotBlank()) { "name cannot be blank" }
        require(description.isNotBlank()) { "description cannot be blank" }
        require(inputKey.isNotBlank()) { "inputKey cannot be blank" }
        require(outputKey.isNotBlank()) { "outputKey cannot be blank" }
    }
}

@Serializable
data class ToDo(
    val content: String,
    val status: Status
) {
    enum class Status {
        PENDING,
        IN_PROGRESS,
        COMPLETED
    }
}

class State(initData: Map<String, Any>) : MessagesState<Message>(initData) {

    companion object {
        val SCHEMA: Map<String, Channel<*>> = MessagesState.SCHEMA + mapOf("files" to FileChannel())

        fun serializer(): StateSerializer<State> {
            val serializer = ObjectStreamStateSerializer { State(it) }
            serializer.mapper().register(UserMessage::class.java, UserMessageSerializer())
            serializer.mapper().register(AiMessage::class.java, AiMessageSerializer())
            return serializer
        }
    }

    fun todos(): List<ToDo> {
        return value<List<ToDo>>("todos").orElseGet { emptyList() }
    }

    fun files(): Map<String, String> {
        return value<Map<String, String>>("files").orElseGet { emptyMap() }
    }

    /** 更新状态 */
    fun put(key: String, value: Any) {
        data()[key] = value
    }
}
