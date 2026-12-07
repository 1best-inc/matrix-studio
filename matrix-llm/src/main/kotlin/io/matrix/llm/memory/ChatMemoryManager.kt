package io.matrix.llm.memory

import dev.langchain4j.agent.tool.ToolExecutionRequest
import dev.langchain4j.data.message.*
import dev.langchain4j.memory.ChatMemory
import dev.langchain4j.memory.chat.ChatMemoryProvider
import dev.langchain4j.memory.chat.MessageWindowChatMemory
import io.matrix.llm.tools.file.FileManager
import org.slf4j.LoggerFactory

class MemoryException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

class ChatMemoryManager private constructor() : ChatMemoryProvider {
    private val memories = mutableMapOf<String, MessageWindowChatMemory>()
    private val chatMemoryStore = JsonlChatMemoryStore()
//    private val ragManager = RagManager.getInstance()
    private var defaultMemorySize = 100
    private val projectDir: String get() = FileManager.workDir
    private var useAgentsMdInPrompt: Boolean = true
    private var enableSemanticRetrieval: Boolean = false

    fun initializeByKey(memoryKey: String, memorySize: Int = defaultMemorySize) {
        try {
            val size = if (memorySize <= 0) defaultMemorySize else memorySize
            if (memories.containsKey(memoryKey)) {
                memories[memoryKey]?.clear()
                log.debug("Cleared existing memory for key: {}", memoryKey)
            }
            createChatMemory(memoryKey, size)
            log.debug("Chat memory initialized for key: {}", memoryKey)
        } catch (e: Exception) {
            throw MemoryException("Failed to initialize chat memory", e)
        }
    }

    fun clearMemoryByKey(memoryKey: String) {
        try {
            val memory = memories[memoryKey]
            if (memory != null) {
                memory.clear()
                log.debug("Cleared memory for key: {}", memoryKey)
            } else {
                log.warn("Attempted to clear memory for non-existent key: {}", memoryKey)
            }
        } catch (e: Exception) {
            throw MemoryException("Failed to clear memory for key: $memoryKey", e)
        }
    }

    fun prepareMemory(memoryKey: String, systemPrompt: String? = null) {
        try {
            if (!memories.containsKey(memoryKey)) {
                initializeByKey(memoryKey)
            }

            if (memories[memoryKey]?.messages()?.isEmpty() == true) {
                log.debug("Preparing memory with initial system message if needed")

                val augmentedPrompt = buildAugmentedSystemPrompt(systemPrompt)
                if (augmentedPrompt != null && augmentedPrompt.isNotEmpty()) {
                    addMessageByKey(memoryKey, SystemMessage.from(augmentedPrompt))
                    log.debug("Added augmented system message to memory")
                }
            }
        } catch (e: Exception) {
            throw MemoryException("Failed to prepare memory", e)
        }
    }

    /**
     * 构建增强的系统提示词
     */
    private fun buildAugmentedSystemPrompt(basePrompt: String?): String? {
        val promptBuilder = StringBuilder()

        if (!basePrompt.isNullOrEmpty()) {
            promptBuilder.append(basePrompt)
        }

        promptBuilder.append("\n<PROJECT_ROOT>").append(projectDir).append("</PROJECT_ROOT>")
            .append("\nAll file paths in tool calls are relative to this project root directory.\n")

        if (useAgentsMdInPrompt) {
            val agentsMdContent = FileManager.readFile("AGENTS.md")
            if (!agentsMdContent.isNullOrEmpty()) {
                promptBuilder.append("\n<ProjectContext>\n").append(agentsMdContent).append("\n</ProjectContext>\n")
            }
        }

        return if (promptBuilder.isEmpty()) null else promptBuilder.toString()
    }

    /**
     * 将重要对话内容存入向量存储，用于长期语义检索
     */
    fun summarizeAndStore(memoryKey: String) {
        val memory = memories[memoryKey] ?: return
        val messages = memory.messages()
        if (messages.isEmpty()) return

        try {
            val conversationSummary = buildConversationSummary(messages)
            val tempFile = java.io.File.createTempFile("conv_${memoryKey}_", ".md")
            tempFile.writeText(conversationSummary)
//            ragManager.loadDocument(tempFile.absolutePath)
            tempFile.delete()
            log.info("Stored conversation summary for key: {}", memoryKey)
        } catch (e: Exception) {
            log.warn("Failed to summarize and store conversation: ${e.message}")
        }
    }

    private fun buildConversationSummary(messages: List<ChatMessage>): String {
        return buildString {
            append("# Conversation Summary\n\n")
            append("Date: ${java.time.LocalDateTime.now()}\n\n")

            messages.forEach { message ->
                when (message) {
                    is UserMessage -> append("## User\n${message}\n\n")
                    is AiMessage -> append("## Assistant\n${message}\n\n")
                    is SystemMessage -> append("## System\n${message}\n\n")
                    is ToolExecutionRequest -> append("## Tool Request: ${message.name()}\n${message.arguments()}\n\n")
                    is ToolExecutionResultMessage -> append("## Tool Result\n${message.text() ?: ""}\n\n")
                }
            }
        }
    }

    fun getChatMemory(memoryKey: String) = memories[memoryKey]

    private fun parseMemoryId(memoryId: String): Pair<String, String> {
        val parts = memoryId.split("|", limit = 2)
        return if (parts.size == 2) parts[0] to parts[1] else FileManager.workDir to memoryId
    }

    fun removeMemory(memoryKey: String) {
        val memory = memories.remove(memoryKey) ?: return

        // 在移除前保存摘要
        if (enableSemanticRetrieval) {
            summarizeAndStore(memoryKey)
        }
        memory.clear()
    }

    fun hasMemory(memoryKey: String): Boolean = memories.containsKey(memoryKey)

    fun isEmpty(memoryKey: String): Boolean {
        return memories[memoryKey]?.messages()?.isEmpty() ?: true
    }

    private fun addMessageByKey(memoryKey: String, message: ChatMessage) {
        val memory = memories[memoryKey] ?: throw MemoryException("Chat memory not initialized for key: $memoryKey")

        // 防止重复添加
        val currentMessages = memory.messages()
        if (currentMessages.isNotEmpty()) {
            val lastMessage = currentMessages.last()
            if (lastMessage::class == message::class && lastMessage.toString() == message.toString()) {
                log.warn("Prevented duplicate message addition for key: {}", memoryKey)
                return
            }
        }

        memory.add(message)
    }

    private fun createChatMemory(memoryKey: String, memorySize: Int) {
        val chatMemory = MessageWindowChatMemory.builder()
            .id("matrix-$memoryKey")
            .chatMemoryStore(chatMemoryStore)  // 使用文件存储而不是内存存储
            .maxMessages(memorySize)
            .build()
        memories[memoryKey] = chatMemory
    }

    override fun get(memoryKey: Any): ChatMemory? {
        val memoryId = memoryKey.toString()
        prepareMemory(memoryId)
        return memories[memoryId]
    }

    companion object {
        private val log = LoggerFactory.getLogger(ChatMemoryManager::class.java)

        @Volatile
        private var instance: ChatMemoryManager? = null

        fun getInstance(): ChatMemoryManager {
            return instance ?: synchronized(this) {
                instance ?: ChatMemoryManager().also { instance = it }
            }
        }
    }
}