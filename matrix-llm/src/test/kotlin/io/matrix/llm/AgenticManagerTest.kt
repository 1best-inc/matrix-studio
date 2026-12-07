package io.matrix.llm

import dev.langchain4j.agentic.supervisor.SupervisorAgent
import dev.langchain4j.http.client.okhttp.OkHttpClient
import dev.langchain4j.model.chat.ChatModel
import dev.langchain4j.model.chat.StreamingChatModel
import dev.langchain4j.model.openai.OpenAiChatModel
import dev.langchain4j.model.openai.OpenAiStreamingChatModel
import io.matrix.llm.agentic.AgenticFactory
import io.matrix.llm.agentic.UntypedFactory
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

class AgenticManagerTest {
    val LOG: Logger = LoggerFactory.getLogger(AgenticManagerTest::class.java)

    var supervisor: SupervisorAgent? = null

    var unTypedSupervisor: SupervisorAgent? = null

    @BeforeEach
    fun setUp() {
        val chatModel = deepseek()
        val styleReviewAgent = AgenticFactory.styleReviewAgent(chatModel)
        val securityScanAgent = AgenticFactory.securityScanAgent(chatModel)
        val reviewReportAgent = AgenticFactory.reviewReportAgent(chatModel)
        supervisor =
            AgenticFactory.codeReviewSupervisor(chatModel, styleReviewAgent, securityScanAgent, reviewReportAgent)

        val untypedStyleReview = UntypedFactory.styleReviewAgent(chatModel)
        val untypedSecurityScan = UntypedFactory.securityScanAgent(chatModel)
        val untypedReviewReport = UntypedFactory.reviewReportAgent(chatModel)

        unTypedSupervisor =
            UntypedFactory.codeReviewSupervisor(chatModel, untypedStyleReview,untypedSecurityScan, untypedReviewReport)

        AIResourceManager.initialize(
            listOf("classpath://commands"),
            listOf(),
            listOf("classpath://agents"),
            listOf(),
            emptyList(),
            AgenticManagerTest::class.java.classLoader
        )
    }

    @Test
    fun test_yaml_agent(): Unit = runBlocking {
        val code = """
            public class userController {  // 风格：类名应大驼峰
                // 安全：硬编码数据库密码
                private String dbPassword = "example-password";
                
                public String GetUserInfo(int userId) {  // 风格：方法名应小驼峰
                    // 安全：SQL 注入漏洞（字符串拼接）
                    String sql = "SELECT * FROM users WHERE id = " + userId;
                    Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost/db", "root", dbPassword);
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(sql);
                    
                    if (rs.next()) {
                        return rs.getString("name");
                    }
                    return null;  // 风格：应抛出异常或返回 Optional
                }
            }
        """
        val chatModel = deepseek()
        val agentName = "code-review-agent"

        withContext(Dispatchers.IO) {
            val responseFlow = AIResourceManager.execute(
                AIExecutionParams(agentName, code, chatModel, null)
            )
            val formatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")

            responseFlow.collect {
                println("${LocalTime.now().format(formatter)}: $it")
            }
        }
    }

    @Test
    fun test_execute_agent(): Unit = runBlocking {
        val code = """
            public class userController {  // 风格：类名应大驼峰
                // 安全：硬编码数据库密码
                private String dbPassword = "example-password";
                
                public String GetUserInfo(int userId) {  // 风格：方法名应小驼峰
                    // 安全：SQL 注入漏洞（字符串拼接）
                    String sql = "SELECT * FROM users WHERE id = " + userId;
                    Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost/db", "root", dbPassword);
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(sql);
                    
                    if (rs.next()) {
                        return rs.getString("name");
                    }
                    return null;  // 风格：应抛出异常或返回 Optional
                }
            }
        """
        withContext(Dispatchers.IO) {
            val scope = supervisor?.invoke("请对以下代码进行全面 Review：\n ${code}")
            println(scope)
        }
    }

    @Test
    fun test_execute_untyped(): Unit = runBlocking {
        val code = """
            public class userController {  // 风格：类名应大驼峰
                // 安全：硬编码数据库密码
                private String dbPassword = "example-password";
                
                public String GetUserInfo(int userId) {  // 风格：方法名应小驼峰
                    // 安全：SQL 注入漏洞（字符串拼接）
                    String sql = "SELECT * FROM users WHERE id = " + userId;
                    Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost/db", "root", dbPassword);
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(sql);
                    
                    if (rs.next()) {
                        return rs.getString("name");
                    }
                    return null;  // 风格：应抛出异常或返回 Optional
                }
            }
        """
        withContext(Dispatchers.IO) {
            val scope = unTypedSupervisor?.invoke("请对以下代码进行全面 Review：\n ${code}")
            println(scope)
        }
    }

    private fun deepseek(): ChatModel {
        val apiKey = System.getenv("DEEPSEEK_API_KEY") ?: ""
        val baseUrl = "https://api.deepseek.com"
        val modelName = "deepseek-reasoner"

        return OpenAiChatModel.builder()
            .apiKey(apiKey)
            .baseUrl(baseUrl)
            .logResponses(true)
            .logRequests(true)
            .logger(LOG)
            .parallelToolCalls(true)
            .httpClientBuilder(OkHttpClient.builder())
            .timeout(Duration.ofSeconds(450))
            .modelName(modelName)
            .build()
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