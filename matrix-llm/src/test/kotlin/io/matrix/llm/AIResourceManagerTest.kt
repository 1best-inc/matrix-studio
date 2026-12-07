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

class AIResourceManagerTest {
    val LOG: Logger = LoggerFactory.getLogger(AIResourceManagerTest::class.java)

    @BeforeEach
    fun setUp() {
        AIResourceManager.initialize(
            listOf("classpath://commands"),
            listOf("classpath://skills", "~/.claude/skills"),
            listOf("classpath://agents"),
            listOf("classpath://graphs"),
            emptyList(),
            AIResourceManagerTest::class.java.classLoader
        )
    }

    @Test
    fun test_generate() = runBlocking {
        val streamingChatModel = deepseekStreaming()
        val skillName = "java-generate"
        val arguments = """根据业务方法上下文生成方法体代码
                        文件路径：src/main/java/com/example/order/service/OrderService.java
                        方法签名：void cancelOrderLine(CancelOrderLineCmd cmd)""".trimIndent()
        withContext(Dispatchers.IO) {
            val responseFlow =
                AIResourceManager.execute(AIExecutionParams(skillName, arguments, null, streamingChatModel))

            val formatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")
            responseFlow.collect {
                println("${LocalTime.now().format(formatter)}: $it")
            }
        }
    }

    @Test
    fun test_exec_command() = runBlocking {
        val streamingChatModel = deepseekStreaming()
        val commandName = "hello"
        val arguments = """上海常住人口有多少？""".trimIndent()
        withContext(Dispatchers.IO) {
            val responseFlow =
                AIResourceManager.execute(AIExecutionParams(commandName, arguments, null, streamingChatModel))

            val formatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")
            responseFlow.collect {
                println("${LocalTime.now().format(formatter)}: $it")
            }
        }
    }

    @Test
    fun test_execute() = runBlocking {
        val streamingChatModel = deepseekStreaming()
        val skillName = "java-modeling"
        val arguments = """
            目标：订单领域建模
            业务要素：
            1. 订单(Order)：聚合根，包含订单ID、买家ID、总金额、订单状态、下单时间
            2. 订单项(OrderLine)：实体，包含商品ID、单价、数量
            3. 创建订单命令(CreateOrderCmd)：包含买家ID、订单项列表、幂等键
            业务规则：
            - 订单ID全局唯一
            - 订单项不能为空
            - 幂等键防止重复创建
        """.trimIndent()
        withContext(Dispatchers.IO) {
            val responseFlow =
                AIResourceManager.execute(AIExecutionParams(skillName, arguments, null, streamingChatModel))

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
