package io.matrix.llm

import dev.langchain4j.http.client.okhttp.OkHttpClient
import dev.langchain4j.model.chat.StreamingChatModel
import dev.langchain4j.model.openai.OpenAiStreamingChatModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.time.Duration
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class DeepAgentSystemTest {
    val LOG: Logger = LoggerFactory.getLogger(DeepAgentSystemTest::class.java)

    @BeforeEach
    fun setUp() {
        AIResourceManager.initialize(
            listOf("classpath://commands"),
            listOf("classpath://skills", "~/.claude/skills"),
            listOf("classpath://agents"),
            listOf("classpath://graphs"),
            listOf(),
            AIResourceManagerTest::class.java.classLoader
        )
    }

    @Test
    fun test_execute_plugin_from_file() = runBlocking {
        val streamingChatModel = deepseekStreaming()

        // 从 JSON 文件加载插件
        val resourceName = "test-graph"

        // 创建执行参数
        val params = AIExecutionParams(
            resourceName = resourceName,
            arguments = "上海常住人口有多少？",
            chatModel = null,
            streamingChatModel = streamingChatModel
        )

        withContext(Dispatchers.IO) {
            val responseFlow = AIResourceManager.execute(params)
            val formatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")

            responseFlow.collect {
                println("${LocalTime.now().format(formatter)}: $it")
            }
        }
    }

    private fun deepseekStreaming(): StreamingChatModel {
        val apiKey = System.getenv("DEEPSEEK_API_KEY") ?: ""
        val baseUrl = "https://api.deepseek.com"
        val modelName = "deepseek-reasoner"

        return OpenAiStreamingChatModel.builder()
            .apiKey(apiKey)
            .baseUrl(baseUrl)
            .logResponses(true)
            .logRequests(true)
            .logger(LOG)
            .parallelToolCalls(true)
            .httpClientBuilder(OkHttpClient.builder())
            .timeout(Duration.ofSeconds(15))
            .modelName(modelName)
            .build()
    }
}