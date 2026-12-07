package io.matrix.llm

import dev.langchain4j.data.message.ToolExecutionResultMessage
import dev.langchain4j.service.*
import dev.langchain4j.service.tool.ToolArgumentsErrorHandler
import dev.langchain4j.service.tool.ToolErrorContext
import dev.langchain4j.service.tool.ToolErrorHandlerResult
import io.matrix.llm.agent.AgentManager
import io.matrix.llm.command.CommandManager
import io.matrix.llm.graph.DeepAgentSystem
import io.matrix.llm.mcp.MCPClientManager
import io.matrix.llm.memory.ChatMemoryManager
import io.matrix.llm.models.StreamEvent
import io.matrix.llm.plugin.PluginManager
import io.matrix.llm.skill.SkillManager
import io.matrix.llm.skill.event.DefaultSkillEventHandler
import io.matrix.llm.skill.event.EventAdapter
import io.matrix.llm.tools.AIToolManager
import io.matrix.llm.tools.ToolCommand
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import java.net.URI
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

/**
 * AI资源管理器接口，用于管理各种AI交互资源
 * @param R 资源类型
 */
interface AIResourceManager<R : AIResource> : AIExecutor<R> {
    /** 加载资源 */
    fun loadResources()

    /** 获取资源 */
    fun getResource(name: String): R?

    /** 刷新资源 */
    fun reload(resourcePath: Path)

    /** 单例管理 */
    companion object {
        private val managerMap: MutableMap<String, AIResourceManager<*>> = mutableMapOf()
        private val resourceMap: MutableMap<String, AIResource> = mutableMapOf()
        var classLoader: ClassLoader = Thread.currentThread().contextClassLoader

        private val supervisorJob = SupervisorJob()
        private val watcherScope = CoroutineScope(supervisorJob + Dispatchers.IO)
        private var AIResourceWatcher: AIResourceWatcher? = null
        private val registeredPaths: MutableList<Pair<Path, String>> = mutableListOf()

        fun getAllResource() = resourceMap.values

        fun initialize(
            commands: List<String>,
            skills: List<String>,
            agents: List<String>,
            graphs: List<String>,
            plugins: List<String>,
            classLoader: ClassLoader
        ) {
            if (!isInitialized()) {
                val pluginManager = PluginManager(*plugins.toTypedArray())

                val pluginCommandPaths = pluginManager.getResourceDirsByType("command")
                val pluginSkillPaths = pluginManager.getResourceDirsByType("skill")
                val pluginAgentPaths = pluginManager.getResourceDirsByType("agent")
                val pluginGraphPaths = pluginManager.getResourceDirsByType("graph")

                val commandPaths = commands + pluginCommandPaths
                val skillPaths = skills + pluginSkillPaths
                val agentPaths = agents + pluginAgentPaths
                val graphPaths = graphs + pluginGraphPaths

                CommandManager(*commandPaths.toTypedArray())
                SkillManager(*skillPaths.toTypedArray())
                AgentManager(*agentPaths.toTypedArray())
                DeepAgentSystem(*graphPaths.toTypedArray())

                // 初始化 MCP Client Manager
                initializeMCPClientManager(classLoader)

                // 初始化文件监听（只监听用户指定的路径，不监听plugins）
                initializeWatcher()

                // 注册监听路径（只监听用户传入的，不监听plugins的）
                watchForResourceManager(commands, "command")
                watchForResourceManager(skills, "skill")
                watchForResourceManager(agents, "agent")
                watchForResourceManager(graphs, "graph")
            }
            this.classLoader = classLoader
        }

        /**
         * 初始化文件监听
         */
        private fun initializeWatcher() {
            AIResourceWatcher = AIResourceWatcher(watcherScope)
            AIResourceWatcher?.start()
        }

        /**
         * 初始化 MCP Client Manager
         */
        private fun initializeMCPClientManager(classLoader: ClassLoader) {
            try {
                val mcpConfigUrl = classLoader.getResource("mcp/mcp-config.json")
                if (mcpConfigUrl != null) {
                    val configPath = when (mcpConfigUrl.protocol) {
                        "file" -> {
                            Paths.get(mcpConfigUrl.toURI())
                        }

                        "jar" -> {
                            // 资源在 JAR 包中，需要复制到临时文件
                            val tempFile = Files.createTempFile("mcp-config", ".json")
                            mcpConfigUrl.openStream().use { input ->
                                Files.copy(input, tempFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING)
                            }
                            tempFile
                        }

                        else -> {
                            println("Unsupported protocol: ${mcpConfigUrl.protocol}")
                            return
                        }
                    }
                    MCPClientManager.initialize(configPath)
                    println("MCP Client Manager initialized from: $configPath")
                } else {
                    println("MCP config file not found in classpath, MCP Client Manager not initialized")
                }
            } catch (e: Exception) {
                println("Failed to initialize MCP Client Manager: ${e.message}")
            }
        }

        /**
         * 注册需要监听的路径
         */
        private fun watchForResourceManager(paths: List<String>, resourceType: String) {
            paths.forEach { pathStr ->
                try {
                    val path = if (pathStr.startsWith("classpath:/")) {
                        val classpathPath = pathStr.removePrefix("classpath:/")
                        val resourceUrl = classLoader.getResource(classpathPath)
                        if (resourceUrl?.protocol == "file") {
                            Paths.get(resourceUrl.toURI())
                        } else {
                            null
                        }
                    } else {
                        Paths.get(pathStr)
                    }

                    if (path != null && Files.exists(path)) {
                        registeredPaths.add(path to resourceType)
                        getManager(resourceType)?.let { manager ->
                            AIResourceWatcher?.watchPath(path, resourceType, manager)
                        }
                    }
                } catch (e: Exception) {
                    println("Failed to register watch path for $resourceType: $pathStr: ${e.message}")
                }
            }
        }

        fun isInitialized() = managerMap.isNotEmpty()

        /**
         * 注册实例
         * @param instance 实例
         */
        fun registerManager(manager: AIResourceManager<*>) {
            managerMap[manager.resourceType] = manager
        }

        fun getManager(resourceType: String): AIResourceManager<*>? = managerMap[resourceType]

        /** 注册资源 */
        fun registerResource(resource: AIResource) {
            resourceMap[resource.name] = resource
        }

        /** 获取资源 */
        fun getResource(resourceName: String): AIResource? {
            return resourceMap[resourceName]
        }

        /** 获取工具 */
        fun getToolByNames(toolNames: List<String>): List<ToolCommand<*, *>> =
            ToolCommand.getByName(AIResourceManager.classLoader, *toolNames.toTypedArray())

        /** 获取工具 */
        fun getAllowedTools(resources: List<String>): List<ToolCommand<*, *>> {
            return resources.map {
                val resource = getResource(it)
                resource?.let {
                    getAllowedTools(resource)
                } ?: emptyList()
            }.reduce { acc, list -> acc + list }
        }

        /** 获取工具 */
        fun getAllowedTools(resource: AIResource): List<ToolCommand<*, *>> =
            resource.getHeader("allowed_tools")
                ?.split(",")
                ?.map { it.trim() }
                ?.let { ToolCommand.getByName(AIResourceManager.classLoader, *it.toTypedArray()) }
                ?: emptyList()

        /**
         * 执行指定类型的资源
         * @param resourceType 资源类型
         * @param chatModel 聊天模型
         * @param params 执行参数
         * @return 事件流
         */
        fun execute(params: AIExecutionParams): Flow<StreamEvent> {
            return channelFlow {
                try {
                    val resource = getResource(params.resourceName)
                    val manager = managerMap[resource?.type]
                    if (resource != null && manager != null) {
                        val executor = manager as AIExecutor<AIResource>
                        val result = executor.execute(resource, params)
                        // 转发事件流
                        result.collect { event ->
                            send(event)
                        }
                        return@channelFlow
                    }
                    // 没有找到资源管理器
                    send(StreamEvent.Error("Resource manager for type '$resource?.type' not found."))
                } catch (ex: Exception) {
                    send(StreamEvent.Error(ex.message ?: ""))
                }
            }
        }

        fun invoke(params: AIExecutionParams): String = runBlocking {
            var result: String? = null
            execute(params).collect { event ->
                when (event) {
                    is StreamEvent.SkillEnd -> {
                        result = event.result
                    }

                    else -> {
                        // 忽略其他事件
                    }
                }
            }
            result ?: throw RuntimeException("No SkillEnd event found")
        }

        /**
         * 优雅关闭资源管理器
         */
        fun shutdown() {
            println("Shutting down AIResourceManager...")

            // 关闭 MCP Client Manager
            try {
                MCPClientManager.getInstance().closeAll()
            } catch (e: Exception) {
                println("Failed to close MCP Client Manager: ${e.message}")
            }

            // 停止文件监听
            AIResourceWatcher?.shutdown()
            AIResourceWatcher = null

            // 取消协程
            supervisorJob.cancel()

            // 清理资源
            managerMap.clear()
            resourceMap.clear()
            registeredPaths.clear()

            println("AIResourceManager shut down successfully")
        }

    }
}

/**
 * 抽象资源管理器，提供通用的资源管理功能
 * @param R 资源类型
 */
abstract class BaseResourceManager<R : AIResource> : AIResourceManager<R> {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    override fun getResource(name: String): R? {
        return AIResourceManager.getResource(name) as R
    }

    override fun reload(resourcePath: Path) {
        println("Reloading resources from: $resourcePath")
        try {
            loadResources()
            println("Resources reloaded successfully from: $resourcePath")
        } catch (e: Exception) {
            println("Failed to reload resources: ${e.message}")
        }
    }

    protected fun getAllowedTools(resource: AIResource): List<ToolCommand<*, *>> =
        resource.getHeader("allowed_tools")
            ?.split(",")
            ?.map { it.trim() }
            ?.let { ToolCommand.getByName(AIResourceManager.classLoader, *it.toTypedArray()) }
            ?: emptyList()

    /**
     * 加载资源目录
     * @param dirs 资源目录列表
     * @param fileLoader 文件加载器函数
     */
    protected fun loadResourceDirs(dirs: List<Path>, fileLoader: (Path, String) -> Unit) {
        dirs.forEach { dir ->
            val pathStr = dir.toString()
            if (pathStr.startsWith("classpath:/")) {
                loadFromClasspath(pathStr, fileLoader)
            } else {
                loadFromFileSystem(dir, fileLoader)
            }
        }
    }

    /**
     * 从classpath加载资源
     * @param pathStr classpath路径
     * @param fileLoader 文件加载器函数
     */
    private fun loadFromClasspath(pathStr: String, fileLoader: (Path, String) -> Unit) {
        val classpathPath = pathStr.removePrefix("classpath:/")
        try {
            val classLoader = javaClass.classLoader
            val resourceUrl = classLoader.getResource(classpathPath)
            if (resourceUrl != null) {
                when (resourceUrl.protocol) {
                    "file" -> loadFromClasspathFile(resourceUrl, classpathPath, fileLoader)
                    "jar" -> loadFromClasspathJar(resourceUrl, fileLoader)
                    else -> println("Cannot load resources from unknown protocol: ${resourceUrl.protocol}")
                }
            }
        } catch (e: Exception) {
            println("Failed to load resources from classpath://$classpathPath: ${e.message}")
        }
    }

    /**
     * 从文件系统classpath加载资源
     * @param resourceUrl 资源URL
     * @param classpathPath classpath路径
     * @param fileLoader 文件加载器函数
     */
    private fun loadFromClasspathFile(
        resourceUrl: java.net.URL,
        classpathPath: String,
        fileLoader: (Path, String) -> Unit
    ) {
        try {
            val resourcePath = Paths.get(resourceUrl.toURI())
            if (Files.exists(resourcePath) && Files.isDirectory(resourcePath)) {
                loadFilesFromDirectory(resourcePath, fileLoader)
            }
            println("Loaded resources from classpath://$classpathPath")
        } catch (e: Exception) {
            println("Failed to load resources from classpath file: ${e.message}")
        }
    }

    /**
     * 从JAR文件中加载资源
     * @param resourceUrl 资源URL
     * @param fileLoader 文件加载器函数
     */
    private fun loadFromClasspathJar(resourceUrl: java.net.URL, fileLoader: (Path, String) -> Unit) {
        try {
            val jarPath = resourceUrl.path.substringAfter("!")
            val jarUri = URI.create(resourceUrl.toString().substringBefore("!"))
            val fileSystem = FileSystems.newFileSystem(jarUri, emptyMap<String, Any>())
            val resourcePath = fileSystem.getPath(jarPath)
            if (Files.exists(resourcePath) && Files.isDirectory(resourcePath)) {
                loadFilesFromDirectory(resourcePath, fileLoader)
            }
            println("Loaded resources from JAR: $resourceUrl")
            fileSystem.close()
        } catch (e: Exception) {
            println("Failed to load resources from JAR: ${e.message}")
        }
    }

    /**
     * 从文件系统加载资源
     * @param dir 资源目录
     * @param fileLoader 文件加载器函数
     */
    private fun loadFromFileSystem(dir: Path, fileLoader: (Path, String) -> Unit) {
        if (Files.exists(dir) && Files.isDirectory(dir)) {
            loadFilesFromDirectory(dir, fileLoader)
        }
    }

    /**
     * 从目录加载文件
     * @param dir 目录路径
     * @param fileLoader 文件加载器函数
     */
    protected open fun loadFilesFromDirectory(dir: Path, fileLoader: (Path, String) -> Unit) {
        Files.newDirectoryStream(dir).forEach { path ->
            if (Files.isDirectory(path)) {
                val fileName = path.fileName.toString()
                fileLoader(dir, fileName)
            }
        }
    }

    private val toolsArgsErrorHandler: ToolArgumentsErrorHandler =
        ToolArgumentsErrorHandler { ex: Throwable?, context: ToolErrorContext? ->
            ToolErrorHandlerResult.text(ex?.message)
        }

    /**
     * 通用的流式执行逻辑
     * @param assistantBuilder Assistant构建器
     * @param params 执行参数
     * @param prompt 提示词
     * @param customTools 自定义工具
     * @param streamingHandler 流式处理函数
     * @param chatHandler 聊天处理函数
     * @return 事件流
     */
    protected fun doExecute(
        resource: AIResource, assistantBuilder: AiServices<Assistant>, params: AIExecutionParams,
    ): Flow<StreamEvent> = callbackFlow {
        val allowedTools = getAllowedTools(resource)
        val allTools = allowedTools + params.customTools

        val eventHandler = DefaultSkillEventHandler()
        val eventAdapter = EventAdapter(eventHandler) { event ->
            trySend(event)
        }
        val mcpMgr = MCPClientManager.getInstance()
        val assistant = assistantBuilder
//            .contentRetriever(RagManager.getContentRetriever())
            .tools(*allTools.toTypedArray())
            .toolArgumentsErrorHandler(toolsArgsErrorHandler)
            .toolProvider(mcpMgr.getCodeGraphToolProvider())
            .registerListeners(eventAdapter.createEventListeners())
            .hallucinatedToolNameStrategy { request ->
                ToolExecutionResultMessage.from(
                    request,
                    "Error: tool '${request.name()}' does not exist. Please use one of the available tools."
                )
            }
            .chatMemoryProvider(ChatMemoryManager.getInstance())
            .build()

        val prompt = params.customPrompt ?: resource.processContent(params.arguments)
        if (params.isStreaming()) {
            val tokenStream = assistant.chatStreaming(params.systemMessage, prompt, params.resolveSessionId())
            tokenStream
                .onPartialResponseWithContext { response, context ->
                    params.acquireHandle(context.streamingHandle())
                    trySend(StreamEvent.TextDelta(response.text()))
                }.onPartialThinkingWithContext { thinking, context ->
                    params.acquireHandle(context.streamingHandle())
                    trySend(StreamEvent.ThinkingDelta(thinking.text()))
                }.beforeToolExecution { execution ->
                    val toolId = execution.request().id()
                    val name = execution.request().name()
                    val jsonString = execution.request().arguments()
                    var input = try {
                        val json = json.decodeFromString<JsonObject>(jsonString)
                        json["arg0"]?.jsonObject ?: json
                    } catch (_: Exception) {
                        JsonObject(emptyMap())
                    }
                    val lower = name.lowercase()
                    if (lower == "askuserquestion" || lower == "ask_user_question") {
                        AIToolManager.createDeferred(name)
                        trySend(StreamEvent.PermissionRequest(name, toolId, input))
                    }
                    trySend(StreamEvent.ToolUse(toolId, name, input))
                }.onToolExecuted { execution ->
                    val toolId = execution.request().id()
                    val result = execution.result()
                    val isError = execution.hasFailed()
                    trySend(StreamEvent.ToolResult(toolId, result, isError))
                }.onError { error ->
                    trySend(StreamEvent.Error(error.message ?: "Unknown error"))
                    close(error)
                }.onCompleteResponse { resp ->
                    val usage = resp.tokenUsage()
                    trySend(StreamEvent.Usage(usage.inputTokenCount(), usage.outputTokenCount()))
                    trySend(StreamEvent.SkillEnd(resp.aiMessage().text()))
                    close()
                }.start()
            // 会话结束释放控制权
            awaitClose {
                params.releaseHandle()
            }
        } else {
            val response = assistant.chat(params.systemMessage, prompt, params.resolveSessionId())
            trySend(StreamEvent.SkillEnd(response))
            close()
        }
    }

    /**
     * 内部助手接口，用于流式执行
     */
    interface Assistant {
        @SystemMessage("{{systemMessage}}")
        fun chat(
            @V("systemMessage") systemMessage: String,
            @UserMessage userMessage: String,
            @MemoryId memoryId: String
        ): String

        @SystemMessage("{{systemMessage}}")
        fun chatStreaming(
            @V("systemMessage") systemMessage: String,
            @UserMessage userMessage: String,
            @MemoryId memoryId: String
        ): TokenStream
    }
}
