package io.matrix.llm.tools.web

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolCommand
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

@Serializable
data class WebFetchParams(
    @P("The URL to fetch content from")
    val url: String,
    @P("Prompt for processing the content (optional)")
    val prompt: String = ""
) : ToolParams()

@Serializable
data class WebFetchResult(
    @P("Size of the content in bytes")
    val bytes: Long,
    @P("HTTP status code")
    val code: Int,
    @P("HTTP status text")
    val codeText: String,
    @P("Processed text content (images and links removed)")
    val result: String,
    @P("Time taken in milliseconds")
    val durationMs: Long,
    @P("The URL that was fetched")
    val url: String
) : ToolReturn()

class WebFetchTool : ToolCommand<WebFetchParams, WebFetchResult>("web_fetch") {

    private val log = LoggerFactory.getLogger(WebFetchTool::class.java)
    private val httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build()

    @Tool(
        name = "web_fetch",
        value = ["Fetch and extract text content from a URL, ignoring images and embedded links."]
    )
    override fun execute(params: WebFetchParams): WebFetchResult {
        try {
            val uri = URI.create(params.url)
            if (uri.scheme !in setOf("http", "https")) {
                throw IllegalArgumentException("URL must use http or https scheme")
            }

            val startTime = System.currentTimeMillis()

            val request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(30))
                .header("User-Agent", "Matrix-LLM-Tool/1.0")
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8")
                .GET()
                .build()

            val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
            val content = response.body()
            val code = response.statusCode()
            
            if (code >= 400) {
                throw RuntimeException("HTTP error $code: ${getStatusText(code)}")
            }

            val result = extractTextContent(content, params.prompt)

            val endTime = System.currentTimeMillis()
            val durationMs = endTime - startTime
            val bytes = content.toByteArray().size.toLong()

            log.info("Web fetch completed for URL: '${params.url}', status code: $code, content size: $bytes bytes, duration: $durationMs ms")

            return WebFetchResult(
                bytes = bytes,
                code = code,
                codeText = getStatusText(code),
                result = result,
                durationMs = durationMs,
                url = params.url
            )
        } catch (e: IllegalArgumentException) {
            throw e
        } catch (e: java.net.http.HttpTimeoutException) {
            log.error("Request timed out: ${e.message}")
            throw RuntimeException("Request timed out: ${e.message}", e)
        } catch (e: java.io.IOException) {
            log.error("Network error: ${e.message}")
            throw RuntimeException("Network error: ${e.message}", e)
        } catch (e: Exception) {
            log.error("Unexpected error: {}", e.message, e)
            throw RuntimeException("Unexpected error: ${e.message}", e)
        }
    }

    private fun getStatusText(code: Int): String {
        return when (code) {
            200 -> "OK"
            201 -> "Created"
            301 -> "Moved Permanently"
            302 -> "Found"
            304 -> "Not Modified"
            400 -> "Bad Request"
            401 -> "Unauthorized"
            403 -> "Forbidden"
            404 -> "Not Found"
            408 -> "Request Timeout"
            500 -> "Internal Server Error"
            502 -> "Bad Gateway"
            503 -> "Service Unavailable"
            504 -> "Gateway Timeout"
            else -> "Unknown Status"
        }
    }

    private fun extractTextContent(htmlContent: String, prompt: String): String {
        // 1. 移除脚本和样式块
        var text = htmlContent
            .replace(Regex("<script[^>]*>[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<style[^>]*>[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<!--[\\s\\S]*?-->", RegexOption.IGNORE_CASE), " ")
        
        // 2. 移除图片标签及其内容
        text = text.replace(Regex("<img[^>]+>", RegexOption.IGNORE_CASE), " ")
        
        // 3. 移除链接标签，保留链接文本但移除 href 属性
        text = text.replace(Regex("<a\\s+[^>]*>", RegexOption.IGNORE_CASE), " ")
        text = text.replace(Regex("</a>", RegexOption.IGNORE_CASE), " ")
        
        // 4. 移除所有其他 HTML 标签，保留文本内容
        text = text.replace(Regex("<[^>]+>", RegexOption.IGNORE_CASE), " ")
        
        // 5. 处理 HTML 实体
        text = text.replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace(Regex("&#\\d+;", RegexOption.IGNORE_CASE), " ")
        
        // 6. 压缩多余空白
        text = text.replace(Regex("\\s+"), " ").trim()
        
        // 7. 添加 prompt 上下文（如果提供）
        val result = if (prompt.isNotBlank()) {
            """Prompt: "$prompt"

--- Content Start ---
$text
--- Content End ---"""
        } else {
            """--- Content Start ---
$text
--- Content End ---"""
        }
        
        // 8. 截断过长内容（最多 8000 字符）
        return if (result.length > 8000) {
            result.substring(0, 8000) + "\n\n... (content truncated to 8000 characters)"
        } else {
            result
        }
    }
}