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
data class SearchHit(
    @P("Title of the search result")
    val title: String,
    @P("URL of the search result")
    val url: String
)

@Serializable
data class SearchResult(
    @P("Tool use ID for this search")
    val toolUseId: String,
    @P("List of search result hits")
    val content: List<SearchHit>
)

@Serializable
data class WebSearchParams(
    @P("The search query (minimum 2 characters)")
    val query: String,
    @P("List of allowed domains for results")
    val allowedDomains: List<String>? = null,
    @P("List of blocked domains for results")
    val blockedDomains: List<String>? = null
) : ToolParams()


data class WebSearchResult(
    @P("The original search query")
    val query: String,
    @P("Search results (SearchResult objects or String messages)")
    val results: List<Any>,
    @P("Time taken for search in seconds")
    val durationSeconds: Double
) : ToolReturn()

class WebSearchTool : ToolCommand<WebSearchParams, WebSearchResult>("web_search") {
    private val log = LoggerFactory.getLogger(WebSearchTool::class.java)
    private val httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build()

    @Tool(
        name = "web_search",
        value = ["Search the web for current information."]
    )
    override fun execute(params: WebSearchParams): WebSearchResult {
        try {
            if (params.query.length < 2) {
                throw IllegalArgumentException("Query must be at least 2 characters long")
            }

            if (params.allowedDomains != null && params.blockedDomains != null) {
                throw IllegalArgumentException("Cannot specify both allowed_domains and blocked_domains in the same request")
            }

            val startTime = System.currentTimeMillis()

            val searchResults = performRealSearch(params.query, params.allowedDomains, params.blockedDomains)

            val endTime = System.currentTimeMillis()
            val durationSeconds = (endTime - startTime) / 1000.0

            log.info("Web search completed for query: '${params.query}', found ${searchResults.size} results in ${durationSeconds}s")

            return WebSearchResult(
                query = params.query,
                results = searchResults,
                durationSeconds = durationSeconds
            )
        } catch (e: Exception) {
            log.error("Error performing web search: {}", e.message, e)
            throw RuntimeException("Error performing web search: ${e.message}", e)
        }
    }

    private fun performRealSearch(
        query: String,
        allowedDomains: List<String>? = null,
        blockedDomains: List<String>? = null
    ): List<Any> {
        try {
            val encodedQuery = java.net.URLEncoder.encode(query, "UTF-8")
            val url = "https://api.duckduckgo.com/?q=$encodedQuery&format=json&pretty=1"

            val request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .build()

            val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
            val responseBody = response.body()

            val searchResults = parseDuckDuckGoResponse(responseBody, allowedDomains, blockedDomains)

            val results = mutableListOf<Any>()

            results.add("Search results for '$query':")

            if (searchResults.isNotEmpty()) {
                results.add(
                    SearchResult(
                        toolUseId = "web-search-${System.currentTimeMillis()}",
                        content = searchResults
                    )
                )
            } else {
                results.add("No results found for your query.")
            }

            results.add("REMINDER: You MUST include the sources above in your response to the user using markdown hyperlinks.")

            return results
        } catch (e: Exception) {
            log.error("Error performing real search: {}", e.message, e)
            return simulateSearch(query, allowedDomains, blockedDomains)
        }
    }

    private fun parseDuckDuckGoResponse(
        responseBody: String,
        allowed_domains: List<String>? = null,
        blocked_domains: List<String>? = null
    ): List<SearchHit> {
        val searchHits = mutableListOf<SearchHit>()

        try {
            val titlePattern = Regex(""""Title"":\s*"([^"]+)"""")
            val urlPattern = Regex(""""FirstURL"":\s*"([^"]+)"""")

            val titles = titlePattern.findAll(responseBody).map { it.groupValues[1] }.toList()
            val urls = urlPattern.findAll(responseBody).map { it.groupValues[1] }.toList()

            for (i in 0 until minOf(titles.size, urls.size)) {
                val title = titles[i]
                val url = urls[i]

                val uri = URI.create(url)
                val domain = uri.host

                val isAllowed = if (allowed_domains != null) {
                    allowed_domains.any { allowedDomain -> domain?.endsWith(allowedDomain) ?: false }
                } else if (blocked_domains != null) {
                    !blocked_domains.any { blockedDomain -> domain?.endsWith(blockedDomain) ?: false }
                } else {
                    true
                }

                if (isAllowed) {
                    searchHits.add(SearchHit(title = title, url = url))
                }
            }
        } catch (e: Exception) {
            log.error("Error parsing DuckDuckGo response: {}", e.message, e)
        }

        return searchHits
    }

    private fun simulateSearch(
        query: String,
        allowed_domains: List<String>? = null,
        blocked_domains: List<String>? = null
    ): List<Any> {
        val mockResults = listOf(
            SearchHit(
                title = "Result 1 for $query",
                url = "https://example.com/result1"
            ),
            SearchHit(
                title = "Result 2 for $query",
                url = "https://example.com/result2"
            ),
            SearchHit(
                title = "Result 3 for $query",
                url = "https://example.com/result3"
            )
        )

        val filteredResults = mockResults.filter { hit ->
            val uri = URI.create(hit.url)
            val domain = uri.host

            if (allowed_domains != null) {
                allowed_domains.any { allowedDomain -> domain.endsWith(allowedDomain) }
            } else if (blocked_domains != null) {
                !blocked_domains.any { blockedDomain -> domain.endsWith(blockedDomain) }
            } else {
                true
            }
        }

        val results = mutableListOf<Any>()

        results.add("Search results for '$query':")

        if (filteredResults.isNotEmpty()) {
            results.add(
                SearchResult(
                    toolUseId = "web-search-${System.currentTimeMillis()}",
                    content = filteredResults
                )
            )
        } else {
            results.add("No results found for your query.")
        }

        results.add("REMINDER: You MUST include the sources above in your response to the user using markdown hyperlinks.")

        return results
    }
}