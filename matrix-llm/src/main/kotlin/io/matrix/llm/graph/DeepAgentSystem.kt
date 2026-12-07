package io.matrix.llm.graph

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import com.fasterxml.jackson.module.kotlin.kotlinModule
import com.fasterxml.jackson.module.kotlin.readValue
import io.matrix.llm.AIExecutionParams
import io.matrix.llm.AIResourceManager
import io.matrix.llm.BaseResourceManager
import io.matrix.llm.models.GraphModel
import io.matrix.llm.models.StreamEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.bsc.langgraph4j.RunnableConfig
import java.nio.file.Files
import java.nio.file.Path

class DeepAgentSystem private constructor(private val graphDirs: List<Path>) :
    BaseResourceManager<GraphResource>() {

    override val resourceType: String = "graph"

    init {
        AIResourceManager.registerManager(this)
        loadResources()
    }

    constructor(vararg pluginDirs: String) : this(pluginDirs.map { Path.of(it) })

    constructor(vararg pluginDirs: Path) : this(pluginDirs.toList())

    override fun execute(plugin: GraphResource, params: AIExecutionParams): Flow<StreamEvent> {
        return channelFlow {
            if (null == plugin) {
                return@channelFlow
            }
            // 创建本次执行的专属通道
            val eventChannel = Channel<StreamEvent>(Channel.UNLIMITED)
            val agent = plugin.getAgent()
            val stateGraph = agent?.buildGraph()
            val graph = stateGraph?.compile()
            val job = launch {
                try {
                    send(StreamEvent.StreamStart)
                    val config = RunnableConfig.builder()
//                        .putMetadata("chatModel", params.chatModel)
                        .putMetadata("streamingChatModel", params.streamingChatModel)
                        .putMetadata("eventChannel", eventChannel)
                        .build()
                    graph?.invoke(params.initialState?.data(), config)
                } finally {
                    eventChannel.close()
                    send(StreamEvent.StreamEnd)
                }
            }
            for (event in eventChannel) {
                send(event)
            }
            job.join()
        }
    }

    override fun loadResources() {
        loadResourceDirs(graphDirs) { dir, fileName ->
            if (fileName.endsWith(".yaml") || fileName.endsWith(".yml")) {
                loadPluginFromFile(dir, fileName)
            }
        }
    }

    override fun loadFilesFromDirectory(dir: Path, fileLoader: (Path, String) -> Unit) {
        Files.newDirectoryStream(dir, "*.{yaml,yml}").forEach { file ->
            if (Files.isRegularFile(file)) {
                fileLoader(dir, file.fileName.toString())
            }
        }
    }

    private fun loadPluginFromFile(dir: Path, fileName: String) {
        try {
            val file = dir.resolve(fileName)
            val yamlContent = Files.readString(file)
            val graphModel = yamlMapper.readValue<GraphModel>(yamlContent)
            val deepAgent = DeepAgent(graphModel)
            val plugin = GraphResource(deepAgent)
            AIResourceManager.registerResource(plugin)
            println("Loaded plugin: ${plugin.name} from $dir")
        } catch (e: Exception) {
            println("Failed to load plugin $fileName from $dir: ${e.message}")
        }
    }

    companion object {
        private val yamlMapper by lazy {
            com.fasterxml.jackson.databind.ObjectMapper(YAMLFactory())
                .registerModule(kotlinModule())
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        }

        /**
         * 执行 PluginModel 的静态方法，用于动态规划执行
         * @param graphModel 插件模型
         * @param params 执行参数
         * @return 事件流
         */
        fun execute(graphModel: GraphModel, params: AIExecutionParams): Flow<StreamEvent> {
            // 创建 DeepAgent
            val deepAgent = DeepAgent(graphModel)
            // 创建 PluginResource
            val plugin = GraphResource(deepAgent)
            // 查找 AIResourceManager
            val manager = AIResourceManager.getManager(plugin.type) as DeepAgentSystem
            // 执行资源
            return if (manager == null) {
                flowOf(StreamEvent.Error("Plugin: '${plugin.name}' not found.", "PluginNotFound"))
            } else {
                manager.execute(plugin, params)
            }
        }
    }
}
