package io.matrix.llm.memory

import dev.langchain4j.data.message.ChatMessage
import dev.langchain4j.data.message.ChatMessageDeserializer.messagesFromJson
import dev.langchain4j.data.message.ChatMessageSerializer.messagesToJson
import dev.langchain4j.store.memory.chat.ChatMemoryStore
import org.mapdb.DBMaker
import org.mapdb.DBMaker.fileDB
import org.mapdb.Serializer.INTEGER
import org.mapdb.Serializer.STRING


/**
 * 基于 MapDB 的聊天记忆存储实现
 * 使用 LangChain4j 官方序列化工具，简洁优雅
 */
class MapdbChatMemoryStore(val file: String = "chat-memory.db") : ChatMemoryStore {
    private val db = DBMaker.fileDB(file)
        .transactionEnable()
        .closeOnJvmShutdown()
        .checksumHeaderBypass()
        .fileMmapEnable()
        .fileChannelEnable()
        .allocateStartSize(1024 * 1024)
        .make()
    private val map: MutableMap<String, String> = db.hashMap("messages", STRING, STRING).createOrOpen()

    override fun getMessages(memoryId: Any?): List<ChatMessage> {
        if (memoryId == null) {
            return emptyList()
        }

        val json = map[memoryId.toString()] ?: return emptyList()
        return messagesFromJson(json)
    }

    override fun updateMessages(memoryId: Any?, messages: List<ChatMessage>?) {
        if (memoryId == null || messages.isNullOrEmpty()) {
            return
        }

        val json = messagesToJson(messages)
        map.put(memoryId.toString(), json)
        db.commit()
    }

    override fun deleteMessages(memoryId: Any?) {
        if (memoryId == null) return

        map.remove(memoryId.toString())
        db.commit()
    }
}