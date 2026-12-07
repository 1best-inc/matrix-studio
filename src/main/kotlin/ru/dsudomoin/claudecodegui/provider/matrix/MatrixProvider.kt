package ru.dsudomoin.claudecodegui.provider.matrix

import com.intellij.openapi.diagnostic.Logger
import dev.langchain4j.http.client.okhttp.OkHttpClient
import dev.langchain4j.model.chat.ChatModel
import dev.langchain4j.model.chat.StreamingChatModel
import dev.langchain4j.model.chat.response.StreamingHandle
import dev.langchain4j.model.openai.OpenAiChatModel
import dev.langchain4j.model.openai.OpenAiStreamingChatModel
import io.matrix.llm.AIExecutionParams
import io.matrix.llm.AIResourceManager
import io.matrix.llm.listener.ChatModelLogger
import io.matrix.llm.models.Message
import io.matrix.llm.models.Role
import io.matrix.llm.models.StreamEvent
import io.matrix.llm.tools.AIToolManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import ru.dsudomoin.claudecodegui.provider.AiProvider
import ru.dsudomoin.claudecodegui.service.SettingsService
import java.util.concurrent.atomic.AtomicReference

/**
 * Matrix provider that uses LangChain4j for AI functionality.
 *
 * Implements chat interaction and skill functionality, using the same user directory structure as Claude.
 */
class MatrixProvider : AiProvider {
    override val id = "matrix"
    override val displayName = "Matrix (LangChain4j)"
    val handleRef: AtomicReference<StreamingHandle> = AtomicReference()

    private val log = Logger.getInstance(MatrixProvider::class.java)

    override var sessionId: String? = null
        private set

    /** Set sessionId for resuming a session from history. */
    override fun setResumeSessionId(id: String) {
        sessionId = id
    }

    var projectDir: String? = null

    var aiModel: SettingsService.OpenAiModel? = null

    init {
        // Initialize AIResourceManager
        AIResourceManager.initialize(
            listOf("classpath://commands"),
            listOf("classpath://skills", "~/.claude/skills"),
            listOf("classpath://agents"),
            listOf("classpath://graphs"),
            emptyList(),
            MatrixProvider::class.java.classLoader
        )
    }

    override fun isConfigured(): Boolean {
        return AIResourceManager.isInitialized()
    }

    private fun chatModel(): ChatModel {
        if (aiModel == null) {
            val settings = SettingsService.getInstance()
            val modelId = settings.state.claudeModel
            this.aiModel = settings.getAiModel(modelId)
        }

        val baseUrl = aiModel?.baseUrl
        val modelName = aiModel?.model
        val apiKey = aiModel?.apiKey

        return OpenAiChatModel.builder()
            .baseUrl(baseUrl)
            .httpClientBuilder(OkHttpClient.builder())
            .apiKey(apiKey)
            .sendThinking(true)
            .returnThinking(true)
            .modelName(modelName)
            .listeners(ChatModelLogger())
            .build()
    }

    private fun streamingChatModel(): StreamingChatModel {
        if (aiModel == null) {
            val settings = SettingsService.getInstance()
            val modelId = settings.state.claudeModel
            this.aiModel = settings.getAiModel(modelId)
        }

        val baseUrl = aiModel?.baseUrl
        val modelName = aiModel?.model
        val apiKey = aiModel?.apiKey

        return OpenAiStreamingChatModel.builder()
            .baseUrl(baseUrl)
            .httpClientBuilder(OkHttpClient.builder())
            .apiKey(apiKey)
            .modelName(modelName)
            .sendThinking(true)
            .returnThinking(true)
            .listeners(ChatModelLogger())
            .build()
    }

    /** Send a permission response. */
    override fun sendPermissionResponse(callId: String, allow: Boolean, message: String?) {
        log.info("MatrixProvider: sendPermissionResponse - allow=$allow, message=$message")
        AIToolManager.cancel(callId)
    }

    /** Send an elicitation response. */
    override fun sendElicitationResponse(callId: String, allow: Boolean, value: JsonElement?) {
        log.info("MatrixProvider: sendElicitationResponse - allow=$allow, value=$value")
        value?.let {
            AIToolManager.provideAnswer(callId, value as JsonObject)
        }
    }

    /** Send a permission response with updatedInput. */
    override fun sendPermissionResponseWithInput(callId: String, allow: Boolean, updatedInput: JsonElement) {
        log.info("MatrixProvider: sendPermissionResponseWithInput - allow=$allow, updatedInput=$updatedInput")
        AIToolManager.provideAnswer(callId, updatedInput as JsonObject)
    }

    override fun sendMessage(
        messages: List<Message>,
        model: String,
        maxTokens: Int,
        systemPrompt: String?,
        permissionMode: String,
        streaming: Boolean
    ): Flow<StreamEvent> = channelFlow {
        send(StreamEvent.StreamStart)
        try {
            // Extract the last user message
            val lastUserMessage = messages.lastOrNull { it.role == Role.USER }
            if (lastUserMessage == null) {
                send(StreamEvent.Error("No user message to send."))
                return@channelFlow
            }
            log.info("MatrixProvider: Sending message - model=$model, maxTokens=$maxTokens, streaming=$streaming")

            // Determine skillName and arguments
            val content = lastUserMessage.textContent
            val (skillName, arguments) = if (content.startsWith("/")) {
                // Skill activation format: /skillName arguments...
                // skillName: everything after / until first space
                // arguments: everything after first space
                val firstSpaceIndex = content.indexOf(' ')
                if (firstSpaceIndex > 0) {
                    content.substring(1, firstSpaceIndex) to content.substring(firstSpaceIndex + 1)
                } else {
                    content.substring(1) to ""
                }
            } else {
                // dev-helper mode: use default skill with full content as arguments
                // TODO: Make "dev-helper" configurable
                "dev-helper" to content
            }

            withContext(Dispatchers.IO) {
                // Execute the skill
                val streamingChatModel = streamingChatModel()
                val chatModel = chatModel()
                val responseFlow =
                    AIResourceManager.execute(
                        AIExecutionParams(
                            skillName,
                            arguments,
                            chatModel,
                            streamingChatModel,
                            handleRef = handleRef,
                            sessionId = sessionId
                        )
                    )
                // Forward all events from the skill execution
                responseFlow.collect {
                    send(it)
                }
            }
        } catch (e: CancellationException) {
            abort()
            throw e
        } catch (e: Exception) {
            abort()
            send(StreamEvent.Error("Matrix error: ${e.message}"))
        }
        send(StreamEvent.StreamEnd)
    }

    /**
     * Fetch slash commands including skills.
     * Uses SkillCommandManager to get skills.
     */
    override suspend fun fetchSlashCommands(): List<Pair<String, String>> = withContext(Dispatchers.IO) {
        val allCommands = LinkedHashMap<String, Pair<String, String>>()
        if (AIResourceManager.isInitialized()) {
            val resources = AIResourceManager.getAllResource()
            resources.forEach {
                val commandName = "/" + it.name
                val description = it.description
                if (!allCommands.containsKey(commandName) && it.asSlashCommand) {
                    allCommands[commandName] = (commandName to description) as Pair<String, String>
                }
            }
        }
        return@withContext allCommands.values.toList()
    }


    override fun abort() {
        log.info("MatrixProvider: abort")
        handleRef.get()?.takeIf { !it.isCancelled }?.cancel()
    }

    override fun close() {
        abort()
    }

    override fun setModel(model: String): Boolean {
        val settingsService = SettingsService.getInstance()
        this.aiModel = settingsService.getAiModel(model)
        return true
    }

    override fun setPermissionMode(mode: String): Boolean {
        log.info("MatrixProvider: setPermissionMode - $mode")
        return true
    }

    override fun rewindFiles(userMessageId: String): Boolean {
        log.info("MatrixProvider: rewindFiles - $userMessageId")
        return false
    }

    override fun resetSession() {
        log.info("MatrixProvider: resetSession")
        sessionId = null
    }

    override fun stopTask(taskId: String): Boolean {
        log.info("MatrixProvider: stopTask - $taskId")
        return false
    }
}