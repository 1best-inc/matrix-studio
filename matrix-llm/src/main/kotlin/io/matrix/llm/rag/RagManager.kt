//package io.matrix.llm.rag
//
//import dev.langchain4j.community.store.embedding.jvector.JVectorEmbeddingStore
//import dev.langchain4j.data.document.DocumentSplitter
//import dev.langchain4j.data.document.loader.FileSystemDocumentLoader
//import dev.langchain4j.data.document.parser.TextDocumentParser
//import dev.langchain4j.data.document.splitter.DocumentSplitters
//import dev.langchain4j.data.segment.TextSegment
//import dev.langchain4j.model.embedding.EmbeddingModel
//import dev.langchain4j.model.embedding.onnx.bgesmallzhv15.BgeSmallZhV15EmbeddingModel
//import dev.langchain4j.rag.content.retriever.ContentRetriever
//import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever
//import dev.langchain4j.store.embedding.EmbeddingMatch
//import dev.langchain4j.store.embedding.EmbeddingSearchRequest
//import dev.langchain4j.store.embedding.EmbeddingStore
//import io.matrix.llm.tools.file.FileManager
//import org.slf4j.LoggerFactory
//import java.io.File
//import java.nio.file.Files
//import java.nio.file.Path
//import java.nio.file.Paths
//
//class RagManager {
//
//    private val log = LoggerFactory.getLogger(RagManager::class.java)
//
//    private val embeddingModel: EmbeddingModel by lazy {
//        val cl = Thread.currentThread().getContextClassLoader()
//        try {
//            val modelCl = BgeSmallZhV15EmbeddingModel::class.java.getClassLoader()
//            Thread.currentThread().setContextClassLoader(modelCl)
//            BgeSmallZhV15EmbeddingModel()
//        } finally {
//            Thread.currentThread().setContextClassLoader(cl)
//        }
//    }
//
//    private val documentSplitter: DocumentSplitter = DocumentSplitters.recursive(512, 100)
//    private var contentRetriever: ContentRetriever? = null
//    private val storageBasePath by lazy { Paths.get(FileManager.workDir, ".matrix", "embeddings", "storage") }
//    private var hadInitialized = false
//
//    // 索引重建阈值，达到此数量自动重建并保存
//    private val rebuildThreshold = 1000
//
//    private val embeddingStore: JVectorEmbeddingStore by lazy {
//        createPersistentEmbeddingStore()
//    }
//
//    // 文件类型白名单 - 只处理文本文件
//    private val allowedFileExtensions = setOf(
//        "txt", "md", "markdown", "json", "xml", "yaml", "yml",
//        "properties", "log", "csv", "tsv", "java", "kt", "kts",
//        "py", "js", "ts", "html", "css", "sql", "sh", "bash",
//        "gradle", "xml", "avdl", "proto", "graphql"
//    )
//
//    /**
//     * 检查文件扩展名是否在白名单中
//     */
//    fun isFileTypeAllowed(filePath: String): Boolean {
//        val extension = filePath.substringAfterLast('.', "").lowercase()
//        val isAllowed = extension in allowedFileExtensions
//        if (!isAllowed) {
//            log.warn("File type not allowed: .$extension (file: $filePath)")
//        }
//        return isAllowed
//    }
//
//    /**
//     * 保存嵌入数据到磁盘
//     * JVectorEmbeddingStore 需要显式调用 save() 才能持久化
//     */
//    fun save(): Boolean {
//        return try {
//            embeddingStore.save()
//            log.info("Embedding data saved to: $storageBasePath")
//            true
//        } catch (e: IllegalStateException) {
//            log.warn("Cannot save: persistence is not configured (using in-memory store)")
//            true
//        } catch (e: Exception) {
//            log.error("Failed to save embedding data", e)
//            false
//        }
//    }
//
//    private fun createPersistentEmbeddingStore(): JVectorEmbeddingStore {
//        return try {
//            val store = JVectorEmbeddingStore.builder()
//                .dimension(512)
//                .persistencePath(storageBasePath.toString())
//                .rebuildThreshold(rebuildThreshold)
//                .build()
//
//            // 检查是否已存在持久化数据
//            if (Files.exists(Path.of("$storageBasePath.metadata"))) {
//                hadInitialized = true
//                log.info("Loaded existing embedding store from: $storageBasePath")
//            }
//
//            store
//        } catch (e: Exception) {
//            log.warn("Failed to create persistent embedding store, using in-memory store: ${e.message}")
//            JVectorEmbeddingStore.builder().build()
//        }
//    }
//
//    fun loadDocumentFirst(filePath: String): Boolean {
//        return hadInitialized || loadDocument(filePath)
//    }
//
//    fun loadDocument(filePath: String): Boolean {
//        return try {
//            val path = Paths.get(filePath)
//            if (!Files.exists(path)) {
//                log.warn("Document not found: $filePath")
//                return false
//            }
//
//            // 检查文件类型是否在白名单中
//            if (!isFileTypeAllowed(filePath)) {
//                log.warn("File type not supported for RAG processing: $filePath")
//                return false
//            }
//
//            val document = FileSystemDocumentLoader.loadDocument(path, TextDocumentParser())
//            log.info("Loaded document: ${path.fileName}")
//
//            val segments = documentSplitter.split(document)
//            log.info("Split into ${segments.size} segments")
//
//            storeSegments(filePath, segments)
//            true
//        } catch (e: Exception) {
//            log.error("Failed to load document: $filePath", e)
//            false
//        }
//    }
//
//    fun loadDocumentsFromDirectory(directory: String, filePattern: String = "*.md"): Int {
//
//        val dir = File(directory)
//        if (!dir.isDirectory) {
//            log.warn("Not a directory: $directory")
//            return 0
//        }
//
//        val files = dir.listFiles { _, name ->
//            name.endsWith(filePattern.substring(2))
//        } ?: emptyArray()
//
//        var count = 0
//        files.forEach { file ->
//            // 检查文件类型是否在白名单中
//            if (isFileTypeAllowed(file.absolutePath) && loadDocument(file.absolutePath)) {
//                count++
//            }
//        }
//
//        log.info("Loaded $count documents from $directory")
//        return count
//    }
//
//    private fun storeSegments(filePath: String, segments: List<TextSegment>) {
//        val embeddings = embeddingModel.embedAll(segments).content()
//        val ids = segments.indices.map { "$filePath#$it" }
//        embeddingStore.addAll(ids, embeddings, segments)
//        log.info("Stored ${segments.size} segments for document: $filePath")
//    }
//
//    fun search(query: String, maxResults: Int = 5): List<EmbeddingMatch<TextSegment>> {
//
//        try {
//            val queryEmbedding = embeddingModel.embed(query).content()
//            val request = EmbeddingSearchRequest.builder()
//                .queryEmbedding(queryEmbedding)
//                .maxResults(maxResults)
//                .build()
//            val results = embeddingStore.search(request)
//            return results.matches()
//        } catch (e: Exception) {
//            log.error("Search failed: $query", e)
//            return emptyList()
//        }
//    }
//
//    fun getContext(query: String, maxResults: Int = 5): String {
//        val matches = search(query, maxResults)
//        if (matches.isEmpty()) {
//            return ""
//        }
//
//        return matches.joinToString("\n\n---\n\n") { match ->
//            """(Score: ${String.format("%.4f", match.score())})
//                |${match.embedded().text()}""".trimMargin()
//        }
//    }
//
//    fun getContentRetriever(): ContentRetriever {
//        if (contentRetriever == null) {
//            contentRetriever = EmbeddingStoreContentRetriever.builder()
//                .embeddingStore(embeddingStore)
//                .embeddingModel(embeddingModel)
//                .maxResults(3)
//                .build()
//            log.info("Created ContentRetriever")
//        }
//        return contentRetriever!!
//    }
//
//    fun removeDocument(filePath: String): Boolean {
//
//        try {
//            val path = Paths.get(filePath)
//            if (!Files.exists(path)) {
//                log.warn("Document not found: $filePath")
//                return false
//            }
//
//            val document = FileSystemDocumentLoader.loadDocument(path, TextDocumentParser())
//            val segments = documentSplitter.split(document)
//
//            segments.indices.forEach { index ->
//                embeddingStore.remove("$filePath#$index")
//            }
//
//            log.info("Removed ${segments.size} embeddings for document: $filePath")
//            return true
//        } catch (e: Exception) {
//            log.error("Failed to remove document: $filePath", e)
//            return false
//        }
//    }
//
//    fun reloadDocument(filePath: String): Boolean {
//        removeDocument(filePath)
//        return loadDocument(filePath)
//    }
//
//    fun clear() {
//        embeddingStore.removeAll()
//        log.info("Cleared all RAG data")
//    }
//
//    fun getEmbeddingStore(): EmbeddingStore<TextSegment> {
//        return embeddingStore
//    }
//
//    companion object {
//        private var instance: RagManager? = null
//
//        fun getInstance(): RagManager {
//            return instance ?: synchronized(this) {
//                instance ?: RagManager().also { instance = it }
//            }
//        }
//
//        fun loadDocument(filePath: String) = getInstance().loadDocument(filePath)
//        fun loadDocumentFirst(filePath: String) = getInstance().loadDocumentFirst(filePath)
//        fun loadDocumentsFromDirectory(directory: String, filePattern: String = "*.md") =
//            getInstance().loadDocumentsFromDirectory(directory, filePattern)
//
//        fun search(query: String, maxResults: Int = 5) = getInstance().search(query, maxResults)
//        fun removeDocument(filePath: String) = getInstance().removeDocument(filePath)
//        fun reloadDocument(filePath: String) = getInstance().reloadDocument(filePath)
//        fun clear() = getInstance().clear()
//        fun getContentRetriever() = getInstance().getContentRetriever()
//        fun getEmbeddingStore() = getInstance().getEmbeddingStore()
//        fun isFileTypeAllowed(filePath: String) = getInstance().isFileTypeAllowed(filePath)
//        fun save() = getInstance().save()
//    }
//}