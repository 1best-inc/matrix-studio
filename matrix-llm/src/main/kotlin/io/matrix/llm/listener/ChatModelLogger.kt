package io.matrix.llm.listener

import dev.langchain4j.model.chat.listener.ChatModelErrorContext
import dev.langchain4j.model.chat.listener.ChatModelListener
import dev.langchain4j.model.chat.listener.ChatModelRequestContext
import dev.langchain4j.model.chat.listener.ChatModelResponseContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.ThreadLocalRandom

class ChatModelLogger : ChatModelListener {

    private val requestStartTime = ThreadLocal<Long>()
    private val requestId = ThreadLocal<String>()
    
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")

    override fun onRequest(requestContext: ChatModelRequestContext) {
        val id = generateRequestId()
        requestId.set(id)
        requestStartTime.set(System.currentTimeMillis())
        
        println("[${now()}] ========== AI Request Start ==========")
        println("[${now()}] Request ID: $id")
        
        val chatRequest = requestContext.chatRequest()
        println("[${now()}] Message Count: ${chatRequest.messages().size}")
        
        val lastMessage = chatRequest.messages().lastOrNull()
        if (lastMessage != null) {
            val content = lastMessage.toString()
            val displayContent = if (content.length > 20000) content.substring(0, 20000) + "..." else content
            println("[${now()}] Last Message (first 20000 chars): $displayContent")
        }
    }

    override fun onResponse(responseContext: ChatModelResponseContext) {
        val startTime = requestStartTime.get()
        val id = requestId.get()
        
        if (startTime != null && id != null) {
            val duration = System.currentTimeMillis() - startTime
            
            println("[${now()}] ========== AI Request Complete ==========")
            println("[${now()}] Request ID: $id")
            println("[${now()}] Duration: ${duration}ms (${String.format("%.2f", duration / 1000.0)}s)")
            println("[${now()}] Response Status: SUCCESS")
            
            val chatResponse = responseContext.chatResponse()
            val content = chatResponse.aiMessage().toString()
            val displayContent = if (content.length > 20000) content.substring(0, 20000) + "..." else content
            println("[${now()}] Response (first 20000 chars): $displayContent")
            
            if (duration > 30000) {
                println("[${now()}] WARNING: Request took ${duration}ms (> 30s)")
            }
        }
        
        requestStartTime.remove()
        requestId.remove()
    }

    override fun onError(errorContext: ChatModelErrorContext) {
        val startTime = requestStartTime.get()
        val id = requestId.get()
        
        if (startTime != null && id != null) {
            val duration = System.currentTimeMillis() - startTime
            
            println("[${now()}] ========== AI Request Error ==========")
            println("[${now()}] Request ID: $id")
            println("[${now()}] Duration: ${duration}ms")
            println("[${now()}] Error Message: ${errorContext.error().message}")
        } else {
            println("[${now()}] ========== AI Request Error ==========")
            println("[${now()}] Error Message: ${errorContext.error().message}")
        }
        
        requestStartTime.remove()
        requestId.remove()
    }

    private fun now(): String {
        return LocalDateTime.now().format(formatter)
    }

    private fun generateRequestId(): String {
        return String.format("REQ-%d-%s", System.currentTimeMillis(), 
            ThreadLocalRandom.current().nextInt(100000, 999999))
    }
}