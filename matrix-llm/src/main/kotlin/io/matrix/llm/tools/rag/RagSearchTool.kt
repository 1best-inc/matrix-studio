//package io.matrix.llm.tools.rag
//
//import dev.langchain4j.agent.tool.P
//import dev.langchain4j.agent.tool.Tool
//import dev.langchain4j.store.embedding.EmbeddingMatch
//import dev.langchain4j.data.segment.TextSegment
//import io.matrix.llm.rag.RagManager
//import io.matrix.llm.tools.ToolCommand
//import io.matrix.llm.tools.ToolReturn
//import kotlinx.serialization.Serializable
//import org.slf4j.LoggerFactory
//
//@Serializable
//data class RagSearchParams(
//    @P("The query text to search for")
//    val query: String,
//    @P("Maximum number of results to return (default: 5)")
//    val maxResults: Int = 5
//)
//
//@Serializable
//data class RagSearchResult(
//    @P("The search results containing relevant document segments")
//    val results: String,
//    @P("Whether the search found relevant information")
//    val found: Boolean = true
//) : ToolReturn()
//
//class RagSearchTool : ToolCommand<RagSearchParams, RagSearchResult>("rag_search") {
//    private val log = LoggerFactory.getLogger(RagSearchTool::class.java)
//
//    @Tool(
//        name = "rag_search",
//        value = ["Search for relevant document segments using semantic search.",
//                 "This tool performs vector similarity search to find documents related to the query.",
//                 "The results include source information and similarity scores."]
//    )
//    override fun execute(params: RagSearchParams): RagSearchResult {
//        try {
//            log.info("Searching for: ${params.query}")
//            val matches: List<EmbeddingMatch<TextSegment>> = RagManager.search(params.query, params.maxResults)
//
//            if (matches.isEmpty()) {
//                return RagSearchResult("No relevant information found for query: ${params.query}", false)
//            }
//
//            val results = matches.joinToString("\n\n---\n\n") { match ->
//                """(Score: ${String.format("%.4f", match.score())})
//                    |${match.embedded().text()}""".trimMargin()
//            }
//            return RagSearchResult(results, true)
//        } catch (e: Exception) {
//            log.error("Search failed", e)
//            return RagSearchResult("Error searching: ${e.message}", false)
//        }
//    }
//}
