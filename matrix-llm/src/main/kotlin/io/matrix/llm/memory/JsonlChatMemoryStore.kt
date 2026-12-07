package io.matrix.llm.memory

import dev.langchain4j.data.message.ChatMessage
import dev.langchain4j.data.message.ChatMessageDeserializer
import dev.langchain4j.data.message.ChatMessageSerializer
import dev.langchain4j.store.memory.chat.ChatMemoryStore
import io.matrix.llm.tools.file.FileManager
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.io.File
import java.nio.file.Files

/**
 * 基于 JSONL 文件的聊天记忆存储实现
 * 使用 LangChain4j 官方序列化工具，简洁优雅
 * 
 * 文件结构：
 * - 存储目录: {workDir}/.matrix/memory/
 * - 文件名: {memoryId}.jsonl
 * - 格式: 每行一条 JSON 消息（使用 ChatMessageSerializer）
 */
class JsonlChatMemoryStore : ChatMemoryStore {

    companion object {
        private val log: Logger = LoggerFactory.getLogger(JsonlChatMemoryStore::class.java)
        private const val DEFAULT_DB_DIR = ".matrix/memory"
        private const val FILE_SUFFIX = ".jsonl"
    }

    override fun getMessages(memoryId: Any?): List<ChatMessage> {
        if (memoryId == null) {
            log.warn("memoryId is null")
            return emptyList()
        }

        val file = getMessageFile(memoryId.toString())
        if (!file.exists()) {
            return emptyList()
        }

        return try {
            val lines = Files.readAllLines(file.toPath()).filter { it.isNotBlank() }
            if (lines.isEmpty()) {
                emptyList()
            } else {
                // 使用官方方法批量反序列化
                val jsonArray = "[${lines.joinToString(",")}]"
                ChatMessageDeserializer.messagesFromJson(jsonArray)
            }
        } catch (e: Exception) {
            log.error("Failed to read messages from {}: {}", file, e.message)
            emptyList()
        }
    }

    override fun updateMessages(memoryId: Any?, messages: List<ChatMessage>?) {
        if (memoryId == null || messages.isNullOrEmpty()) {
            return
        }

        val file = getMessageFile(memoryId.toString())
        file.parentFile?.mkdirs()

        try {
            // 使用官方方法序列化每条消息
            val lines = messages.map { ChatMessageSerializer.messageToJson(it) }
            Files.write(file.toPath(), lines)
            log.debug("Updated {} messages for memoryId {}", messages.size, memoryId)
        } catch (e: Exception) {
            log.error("Failed to write messages to {}: {}", file, e.message)
        }
    }

    override fun deleteMessages(memoryId: Any?) {
        if (memoryId == null) return

        val file = getMessageFile(memoryId.toString())
        if (file.exists()) {
            file.delete()
            log.debug("Deleted messages for memoryId {}", memoryId)
        }
    }

    private fun getMessageFile(memoryId: String): File {
        val workDir = FileManager.workDir.ifBlank { System.getProperty("user.dir", ".") }
        return File(workDir, "$DEFAULT_DB_DIR/$memoryId$FILE_SUFFIX")
    }
}