package ru.dsudomoin.claudecodegui.provider

import io.matrix.llm.models.Message
import io.matrix.llm.models.StreamEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.JsonElement

interface AiProvider {
    val id: String
    val displayName: String
    val sessionId: String?

    fun sendMessage(
        messages: List<Message>,
        model: String,
        maxTokens: Int,
        systemPrompt: String? = null,
        permissionMode: String = "default",
        streaming: Boolean = true
    ): Flow<StreamEvent>

    fun isConfigured(): Boolean
    fun sendPermissionResponse(callId: String, allow: Boolean, message: String? = null)
    fun sendElicitationResponse(callId: String, allow: Boolean, value: JsonElement? = null)
    fun sendPermissionResponseWithInput(callId: String, allow: Boolean, updatedInput: JsonElement)
    suspend fun fetchSlashCommands(): List<Pair<String, String>>
    fun setResumeSessionId(id: String)
    fun abort()
    fun close()
    fun setModel(model: String): Boolean
    fun setPermissionMode(mode: String): Boolean
    fun rewindFiles(userMessageId: String): Boolean
    fun resetSession()
    fun stopTask(taskId: String): Boolean
}
