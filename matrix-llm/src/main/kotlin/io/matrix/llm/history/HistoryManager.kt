package io.matrix.llm.history

import io.matrix.llm.models.ContentBlock
import io.matrix.llm.models.Conversation
import io.matrix.llm.models.Message
import io.matrix.llm.models.Role
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import org.slf4j.LoggerFactory
import java.io.File
import java.io.IOException
import java.time.Instant
import java.util.*

class HistoryManager private constructor() {

    companion object {
        private val log = LoggerFactory.getLogger(HistoryManager::class.java)
        private val json = Json {
            ignoreUnknownKeys = true
            prettyPrint = false
            encodeDefaults = true
        }

        @Volatile
        private var instance: HistoryManager? = null

        fun getInstance(): HistoryManager {
            return instance ?: synchronized(this) {
                instance ?: HistoryManager().also { instance = it }
            }
        }
    }

    private val claudeDir: File
        get() = File(System.getProperty("user.home"), ".claude/projects")

    /** Sanitize project path the same way CLI does: non-alphanumeric -> '-' */
    private fun projectDir(projectPath: String): File {
        val sanitized = projectPath.replace(Regex("[^a-zA-Z0-9]"), "-")
        val dir = File(claudeDir, sanitized)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun createConversation(projectPath: String, title: String? = null): Conversation {
        val conversation = Conversation(
            sessionId = UUID.randomUUID().toString(),
            title = title ?: "New Chat"
        )
        saveConversation(projectPath, conversation)
        return conversation
    }

    fun saveConversation(projectPath: String, conversation: Conversation) {
        try {
            val file = File(projectDir(projectPath), "${conversation.sessionId}.jsonl")

            file.bufferedWriter().use { writer ->
                // Write summary line
                val summaryJson = buildJsonObject {
                    put("type", "summary")
                    put("summary", conversation.title)
                    put("leafUuid", conversation.sessionId)
                }
                writer.write(json.encodeToString(summaryJson))
                writer.newLine()

                var parentUuid: String? = null

                for (message in conversation.messages) {
                    val roleName = message.role.name.lowercase()
                    val contentBlocks = message.content.map { block -> blockToJson(block) }

                    val messageJson = buildJsonObject {
                        put("type", roleName)
                        put("timestamp", Instant.ofEpochMilli(message.timestamp).toString())
                        put("sessionId", conversation.sessionId)
                        put("cwd", projectPath)
                        put("gitBranch", "master")
                        put("message", buildJsonObject {
                            put("role", roleName)
                            put("content", buildJsonArray {
                                contentBlocks.forEach { add(it) }
                            })
                        })
                        put("uuid", UUID.randomUUID().toString())
                        put("parentUuid", parentUuid ?: "")
                        put("isSidechain", false)
                        put("userType", "external")
                        put("entrypoint", "sdk-ts")
                        put("version", "2.1.87")
                        if (message.role == Role.USER) {
                            put("isCompactSummary", false)
                        }
                    }
                    writer.write(json.encodeToString(messageJson))
                    writer.newLine()

                    parentUuid = messageJson["uuid"]?.jsonPrimitive?.contentOrNull
                }
            }
            log.debug("Saved conversation {} to {}", conversation.sessionId, file.path)
        } catch (e: IOException) {
            log.error("Failed to save conversation", e)
            throw ConversationException("Failed to save conversation", e)
        }
    }

    fun addMessage(projectPath: String, conversationId: String, message: Message) {
        try {
            val file = File(projectDir(projectPath), "$conversationId.jsonl")
            if (!file.exists()) {
                val conversation = Conversation(
                    sessionId = conversationId,
                    title = "New Chat"
                ).addMessage(message)
                saveConversation(projectPath, conversation)
                return
            }

            var parentUuid: String? = null
            file.bufferedReader().useLines { lines ->
                for (line in lines) {
                    if (line.isBlank()) continue
                    try {
                        val obj = json.parseToJsonElement(line).jsonObject
                        if (obj["type"]?.jsonPrimitive?.contentOrNull in listOf("user", "assistant")) {
                            parentUuid = obj["uuid"]?.jsonPrimitive?.contentOrNull
                        }
                    } catch (_: Exception) {
                    }
                }
            }

            file.bufferedWriter().use { writer ->
                val roleName = message.role.name.lowercase()
                val contentBlocks = message.content.map { block -> blockToJson(block) }

                val messageJson = buildJsonObject {
                    put("type", roleName)
                    put("timestamp", Instant.ofEpochMilli(message.timestamp).toString())
                    put("sessionId", conversationId)
                    put("cwd", projectPath)
                    put("gitBranch", "master")
                    put("message", buildJsonObject {
                        put("role", roleName)
                        put("content", buildJsonArray {
                            contentBlocks.forEach { add(it) }
                        })
                    })
                    put("uuid", UUID.randomUUID().toString())
                    put("parentUuid", parentUuid ?: "")
                    put("isSidechain", false)
                    put("userType", "external")
                    put("entrypoint", "sdk-ts")
                    put("version", "2.1.87")
                    if (message.role == Role.USER) {
                        put("isCompactSummary", false)
                    }
                }
                writer.newLine()
                writer.write(json.encodeToString(messageJson))
            }
            log.debug("Appended message to conversation {}", conversationId)
        } catch (e: IOException) {
            log.error("Failed to add message", e)
            throw ConversationException("Failed to add message", e)
        }
    }

    private fun blockToJson(block: ContentBlock): JsonElement {
        return when (block) {
            is ContentBlock.Text -> buildJsonObject {
                put("type", "text")
                put("text", block.text)
            }
            is ContentBlock.Code -> buildJsonObject {
                put("type", "code")
                put("code", block.code)
                block.language?.let { put("language", it) }
            }
            is ContentBlock.Thinking -> buildJsonObject {
                put("type", "thinking")
                put("thinking", block.text)
            }
            is ContentBlock.ToolUse -> buildJsonObject {
                put("type", "tool_use")
                put("id", block.id)
                put("name", block.name)
                put("input", block.input)
            }
            is ContentBlock.ToolResult -> buildJsonObject {
                put("type", "tool_result")
                put("toolUseId", block.toolUseId)
                put("content", block.content)
                put("isError", block.isError)
            }
            is ContentBlock.CompactBoundary -> buildJsonObject {
                put("type", "compact_boundary")
                put("trigger", block.trigger)
                put("preTokens", block.preTokens)
            }
            is ContentBlock.Image -> buildJsonObject {
                put("type", "image")
                put("source", block.source)
                put("mediaType", block.mediaType)
            }
        }
    }

    fun getConversations(projectPath: String): List<Conversation> {
        try {
            val dir = projectDir(projectPath)
            if (!dir.exists()) {
                return emptyList()
            }

            return dir.listFiles { f ->
                f.extension == "jsonl" && !f.name.startsWith("agent-")
            }?.mapNotNull { file ->
                try {
                    loadConversation(file, projectPath)
                } catch (e: Exception) {
                    log.debug("Failed to load conversation from {}: {}", file.name, e.message)
                    null
                }
            }?.filter { it.messages.size >= 2 }
                ?.sortedByDescending { it.createdAt }
                ?: emptyList()
        } catch (e: Exception) {
            log.error("Failed to get conversations", e)
            throw ConversationException("Failed to get conversations", e)
        }
    }

    fun getConversation(projectPath: String, conversationId: String): Conversation? {
        try {
            val file = File(projectDir(projectPath), "$conversationId.jsonl")
            if (!file.exists()) {
                return null
            }
            return loadConversation(file, projectPath)
        } catch (e: Exception) {
            log.error("Failed to get conversation", e)
            return null
        }
    }

    fun deleteConversation(projectPath: String, conversationId: String) {
        try {
            val dir = projectDir(projectPath)
            val file = File(dir, "$conversationId.jsonl")
            if (file.exists()) {
                file.delete()
                log.debug("Deleted conversation {}", conversationId)
            }

            val sessionDir = File(dir, conversationId)
            if (sessionDir.exists() && sessionDir.isDirectory) {
                sessionDir.deleteRecursively()
                log.debug("Deleted session directory for {}", conversationId)
            }
        } catch (e: Exception) {
            log.error("Failed to delete conversation", e)
            throw ConversationException("Failed to delete conversation", e)
        }
    }

    fun clearAllConversations(projectPath: String) {
        try {
            val dir = projectDir(projectPath)
            if (dir.exists()) {
                dir.listFiles { f ->
                    f.extension == "jsonl" || f.isDirectory
                }?.forEach { file ->
                    if (file.isDirectory) {
                        file.deleteRecursively()
                    } else {
                        file.delete()
                    }
                }
                log.debug("Cleared all conversations for project {}", projectPath)
            }
        } catch (e: Exception) {
            log.error("Failed to clear conversations", e)
            throw ConversationException("Failed to clear conversations", e)
        }
    }

    private fun loadConversation(file: File, projectPath: String): Conversation {
        val sessionId = file.nameWithoutExtension
        val messages = mutableListOf<Message>()
        var title = "New Chat"
        var createdAt = file.lastModified()

        file.bufferedReader().useLines { lines ->
            for (line in lines) {
                if (line.isBlank()) continue
                try {
                    val obj = json.parseToJsonElement(line).jsonObject
                    val type = obj["type"]?.jsonPrimitive?.contentOrNull ?: continue

                    when (type) {
                        "summary" -> {
                            title = obj["summary"]?.jsonPrimitive?.contentOrNull ?: "New Chat"
                        }
                        "user", "assistant" -> {
                            val messageObj = obj["message"]?.jsonObject
                            val contentArray = messageObj?.get("content")?.jsonArray

                            val contentBlocks = contentArray?.mapNotNull { block ->
                                jsonToBlock(block)
                            } ?: emptyList()

                            val role = when (type) {
                                "user" -> Role.USER
                                "assistant" -> Role.ASSISTANT
                                else -> continue
                            }

                            val timestamp = obj["timestamp"]?.jsonPrimitive?.contentOrNull?.let {
                                try {
                                    Instant.parse(it).toEpochMilli()
                                } catch (_: Exception) {
                                    System.currentTimeMillis()
                                }
                            } ?: System.currentTimeMillis()

                            messages.add(Message(role, contentBlocks, timestamp))

                            val msgTimestamp = obj["timestamp"]?.jsonPrimitive?.contentOrNull
                            if (msgTimestamp != null) {
                                try {
                                    val parsed = Instant.parse(msgTimestamp).toEpochMilli()
                                    if (parsed < createdAt) {
                                        createdAt = parsed
                                    }
                                } catch (_: Exception) {
                                }
                            }
                        }
                    }
                } catch (_: Exception) {
                }
            }
        }

        if (title == "New Chat" && messages.isNotEmpty()) {
            val firstUserMessage = messages.find { it.role == Role.USER }
            if (firstUserMessage != null) {
                val textContent = firstUserMessage.textContent.take(60)
                if (textContent.isNotBlank()) {
                    title = if (textContent.length >= 60) "${textContent.take(57)}..." else textContent
                }
            }
        }

        return Conversation(
            sessionId = sessionId,
            title = title,
            createdAt = createdAt
        ).let { conv ->
            var updatedConv = conv
            messages.forEach { msg ->
                updatedConv = updatedConv.addMessage(msg)
            }
            updatedConv
        }
    }

    private fun jsonToBlock(json: JsonElement): ContentBlock? {
        val obj = json.jsonObject
        val type = obj["type"]?.jsonPrimitive?.contentOrNull ?: return null

        return when (type) {
            "text" -> ContentBlock.Text(obj["text"]?.jsonPrimitive?.contentOrNull ?: "")
            "code" -> ContentBlock.Code(
                code = obj["code"]?.jsonPrimitive?.contentOrNull ?: "",
                language = obj["language"]?.jsonPrimitive?.contentOrNull
            )
            "thinking" -> ContentBlock.Thinking(obj["thinking"]?.jsonPrimitive?.contentOrNull ?: "")
            "tool_use" -> ContentBlock.ToolUse(
                id = obj["id"]?.jsonPrimitive?.contentOrNull ?: "",
                name = obj["name"]?.jsonPrimitive?.contentOrNull ?: "",
                input = obj["input"]?.jsonObject ?: JsonObject(emptyMap())
            )
            "tool_result" -> ContentBlock.ToolResult(
                toolUseId = obj["toolUseId"]?.jsonPrimitive?.contentOrNull ?: "",
                content = obj["content"]?.jsonPrimitive?.contentOrNull ?: "",
                isError = obj["isError"]?.jsonPrimitive?.booleanOrNull ?: false
            )
            "compact_boundary" -> ContentBlock.CompactBoundary(
                trigger = obj["trigger"]?.jsonPrimitive?.contentOrNull ?: "manual",
                preTokens = obj["preTokens"]?.jsonPrimitive?.intOrNull ?: 0
            )
            "image" -> ContentBlock.Image(
                source = obj["source"]?.jsonPrimitive?.contentOrNull ?: "",
                mediaType = obj["mediaType"]?.jsonPrimitive?.contentOrNull ?: "image/png"
            )
            else -> null
        }
    }

    fun updateTitle(projectPath: String, conversationId: String, newTitle: String) {
        val conversation = getConversation(projectPath, conversationId)
        if (conversation != null) {
            val updatedConversation = conversation.updateTitle(newTitle)
            saveConversation(projectPath, updatedConversation)
        }
    }
}

class ConversationException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)