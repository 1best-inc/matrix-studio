package io.matrix.llm.agent

import dev.langchain4j.agentic.agent.ErrorContext
import dev.langchain4j.agentic.agent.ErrorRecoveryResult
import dev.langchain4j.agentic.observability.*
import io.matrix.llm.AIExecutionParams
import io.matrix.llm.AIResourceManager
import io.matrix.llm.BaseResourceManager
import io.matrix.llm.models.AgenticModel
import io.matrix.llm.models.StreamEvent
import io.matrix.llm.tools.AIToolManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.serialization.json.*
import java.nio.file.Files
import java.nio.file.Path

/**
 * Agent 资源管理器
 *
 * 负责从 YAML 配置文件加载 Agent 资源，并执行 Agent
 *
 * 使用方式：
 * 1. 创建 AgentManager 实例，指定 agent 配置文件目录
 * 2. 通过 AIResourceManager 获取 AgentResource
 * 3. 调用 execute 方法执行 Agent
 *
 * Agent 配置文件格式为 YAML，位于 agents 目录下
 */
class AgentManager private constructor(val agentDirs: List<Path>) :
    BaseResourceManager<AgentResource>() {

    override val resourceType: String = "agent"

    init {
        AIResourceManager.registerManager(this)
        loadResources()
    }

    constructor(vararg agentDirs: String) : this(agentDirs.map { Path.of(it) })

    constructor(vararg agentDirs: Path) : this(agentDirs.toList())

    override fun loadResources() {
        loadResourceDirs(agentDirs) { dir, fileName ->
            if (fileName.endsWith(".yaml") || fileName.endsWith(".yml")) {
                loadAgentFromFile(dir, fileName)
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

    /**
     * 从 YAML 文件加载 Agent 资源配置
     *
     * @param dir 配置文件所在目录
     * @param fileName 配置文件名
     */
    private fun loadAgentFromFile(dir: Path, fileName: String) {
        try {
            val agent = AgentResource.parse(dir, fileName)
            AIResourceManager.registerResource(agent)
            println("Loaded agent: ${agent.name} from $dir")
        } catch (e: Exception) {
            println("Failed to load agent $fileName from $dir: ${e.message}")
        }
    }

    /**
     * 执行 Agent
     *
     * @param agent Agent 资源实例
     * @param params 执行参数，包含 chatModel、streamingChatModel、arguments 等
     * @return StreamEvent 事件流
     */
    override fun execute(agent: AgentResource, params: AIExecutionParams): Flow<StreamEvent> = callbackFlow {
        val agentModel = agent.getConfig()
        val inputMap = mapOf("input" to params.arguments)

        val listener = AgentExecutionListener(
            params,
            emit = { evt ->
                trySend(evt)
            },
            close = { ex ->
                close(ex)
            }
        )

        try {
            val createdAgent = AgenticFactory.createAgent(agentModel, params, listener)
            val result = AgenticFactory.executeAgent(createdAgent, inputMap)
            trySend(StreamEvent.SkillEnd(result.toString()))
            close()
        } catch (ex: Exception) {
            trySend(StreamEvent.Error(ex.message ?: "Unknown error"))
            close(ex)
        }
    }

    companion object {

        /**
         * 静态执行方法，用于直接通过 AgenticModel 执行 Agent
         *
         * @param agenticModel Agent 配置模型
         * @param params 执行参数
         * @return StreamEvent 事件流
         */
        fun execute(agenticModel: AgenticModel, params: AIExecutionParams): Flow<StreamEvent> = callbackFlow {
            val agent = AgentResource(agenticModel)
            val manager = AIResourceManager.getManager(agent.type) as AgentManager
            if (manager == null) {
                trySend(StreamEvent.Error("Agent: '${agent.name}' not found.", "AgentNotFound"))
                close()
            } else {
                manager.execute(agent, params)
                    .collect { evt ->
                        trySend(evt)
                    }
                close()
            }
        }
    }
}


class AgentExecutionListener(
    private val params: AIExecutionParams,
    private val emit: (StreamEvent) -> Unit,
    private val close: (Throwable?) -> Unit = {},
    private val inheritedBySubagents: Boolean = true
) : AgentListener, (ErrorContext) -> ErrorRecoveryResult {

    override fun invoke(context: ErrorContext): ErrorRecoveryResult {
        close(context.exception)
        return ErrorRecoveryResult.result("异常中断")
    }

    override fun beforeAgentInvocation(agentRequest: AgentRequest?) {
        agentRequest?.agent()?.let { agent ->
            emit(
                StreamEvent.ToolUse(
                    agent.agentId(),
                    "agent",
                    buildJsonObject {
                        put("type", agent.name())
                        put("description", agent.description())
                    }
                )
            )
        }
    }

    override fun afterAgentInvocation(agentResponse: AgentResponse?) {
        agentResponse?.let {
            emit(StreamEvent.TextDelta(agentResponse.output?.toString() ?: ""))
        }
    }

    override fun onAgentInvocationError(invocationError: AgentInvocationError?) {
        invocationError?.let {
            emit(StreamEvent.Error(it.error.message ?: "Unknown error"))
            close(it.error)
        }
    }

    override fun beforeAgentToolExecution(beforeAgentToolExecution: BeforeAgentToolExecution?) {
        beforeAgentToolExecution?.let {
            val execution = it.toolExecution
            val toolId = execution.request().id()
            val name = execution.request().name()
            val jsonString = execution.request().arguments()
            var input = try {
                val json = Json.decodeFromString<JsonObject>(jsonString)
                json["arg0"]?.jsonObject ?: json
            } catch (_: Exception) {
                JsonObject(emptyMap())
            }
            val lower = name.lowercase()
            if (lower == "askuserquestion" || lower == "ask_user_question") {
                AIToolManager.createDeferred(name)
                emit(StreamEvent.PermissionRequest(name, toolId, input))
            }
            emit(StreamEvent.ToolUse(toolId, name, input))
        }
    }

    override fun afterAgentToolExecution(afterAgentToolExecution: AfterAgentToolExecution?) {
        afterAgentToolExecution?.let {
            val request = it.toolExecution.request()
            val result = it.toolExecution.result()
            val isError = it.toolExecution.hasFailed()
            emit(StreamEvent.ToolResult(request.id(), result, isError))
        }
    }

    override fun inheritedBySubagents(): Boolean = inheritedBySubagents
}
