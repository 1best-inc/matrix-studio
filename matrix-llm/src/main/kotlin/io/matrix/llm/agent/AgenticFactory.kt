package io.matrix.llm.agent

import dev.langchain4j.agentic.AgenticServices
import dev.langchain4j.agentic.UntypedAgent
import dev.langchain4j.agentic.planner.AgentArgument
import dev.langchain4j.agentic.supervisor.SupervisorAgent
import dev.langchain4j.agentic.supervisor.SupervisorResponseStrategy
import dev.langchain4j.data.message.ToolExecutionResultMessage
import dev.langchain4j.model.chat.ChatModel
import dev.langchain4j.service.tool.ToolArgumentsErrorHandler
import dev.langchain4j.service.tool.ToolErrorContext
import dev.langchain4j.service.tool.ToolErrorHandlerResult
import dev.langchain4j.skills.Skills
import io.matrix.llm.AIExecutionParams
import io.matrix.llm.AIResourceManager
import io.matrix.llm.command.CommandResource
import io.matrix.llm.models.AgenticModel
import io.matrix.llm.models.MasterConfig
import io.matrix.llm.models.MasterMode
import io.matrix.llm.models.WorkerConfig
import io.matrix.llm.skill.SkillResource


/**
 * Agent 工厂类，负责根据 AgenticModel 配置创建不同类型的 Agent
 *
 * 支持的 Agent 类型：
 * - SupervisorAgent: 监督者模式，协调多个子 Agent 工作
 * - PlannerAgent: 规划者模式，动态规划任务执行步骤
 * - WorkflowAgent: 工作流模式，支持 SEQUENTIAL/PARALLEL/LOOP/CONDITIONAL
 *
 * Worker 支持两种模式：
 * - Skill 模式: 基于 Skill 工具的 Worker
 * - Command 模式: 基于 Command 指令的 Worker
 */
object AgenticFactory {

    /**
     * 根据配置创建 Agent 实例
     *
     * @param model Agent 配置模型，包含 master 和 workers 配置
     * @param params 执行参数，包含 chatModel、streamingChatModel 等
     * @return 创建的 Agent 实例，类型为 SupervisorAgent 或 UntypedAgent
     */
    fun createAgent(model: AgenticModel, params: AIExecutionParams, listener: AgentExecutionListener): Any {
        val master = model.master
        val workers = model.workers
        val chatModel = params.chatModel

        return when (master.mode) {
            MasterMode.PLANNER -> createPlanner(master, workers, chatModel!!, listener)
            MasterMode.SUPERVISOR -> createSupervisor(master, workers, chatModel!!, listener)
            else -> createWorkflowAgent(master, workers, chatModel, listener)
        }
    }

    /**
     * 执行 Agent
     *
     * @param agent 由 createAgent 创建的 Agent 实例
     * @param input 输入参数 Map
     * @return Agent 执行结果
     */
    fun executeAgent(agent: Any, input: Map<String, Any>): Any {
        return when (agent) {
            is UntypedAgent -> agent.invoke(input)
            is SupervisorAgent -> {
                val request = input["request"]?.toString()
                    ?: input["input"]?.toString()
                    ?: input.values.firstOrNull()?.toString()
                    ?: input.toString()
                agent.invoke(request)
            }

            else -> throw IllegalArgumentException("Unsupported agent type: ${agent.javaClass.name}")
        }
    }

    /**
     * 创建 Worker Agent
     *
     * Worker 支持两种模式：
     * - Skill 模式: 加载 Skill 并配置为工具提供者
     * - Command 模式: 加载 Command 内容作为系统消息
     *
     * @param worker Worker 配置
     * @param chatModel 聊天模型（非流式）
     * @param streamingChatModel 流式聊天模型
     */
    private fun createWorker(worker: WorkerConfig, chatModel: ChatModel?): UntypedAgent {
        val builder = AgenticServices.agentBuilder()
            .name(worker.name)
            .description(worker.description)
            .toolArgumentsErrorHandler(toolsArgsErrorHandler)
        //.chatMemoryProvider(ChatMemoryManager.getInstance())

        chatModel?.let { builder.chatModel(it) }

        if (worker.outputKey != null) {
            builder.outputKey(worker.outputKey)
        }

        val arguments = worker.arguments.map {
            AgentArgument(String::class.java, it.name)
        }
        builder.inputs(*arguments.toTypedArray())

        when {
            worker.isSkillBased() -> {
                val skills = loadSkills(worker.skillNames)
                val tools = AIResourceManager.getAllowedTools(worker.skillNames)
                builder
                    .systemMessage(skills.formatAvailableSkills())
                    .userMessage(worker.userMessage)
                    .tools(*tools.toTypedArray())
                    .toolProvider(skills.toolProvider())
                    .hallucinatedToolNameStrategy{ request ->
                        ToolExecutionResultMessage.from(
                            request,
                            "Error: tool '${request.name()}' does not exist. Please use one of the available tools."
                        )
                    }
            }

            worker.isInlineCommandBased() -> {
                // Inline command mode: use inlineCommand directly as system message
                builder
                    .systemMessage(worker.inlineCommand!!)
                    .userMessage(worker.userMessage)
            }

            else -> {
                // External command mode: load command from resource
                val command = loadCommand(worker.commandName!!)
                    ?: throw IllegalArgumentException("Unknown command ${worker.commandName}")
                val tools = AIResourceManager.getAllowedTools(listOf(worker.commandName))
                builder
                    .systemMessage(command.content)
                    .tools(*tools.toTypedArray())
                    .userMessage(worker.userMessage)
            }
        }

        worker.allowedTools.takeIf { it.isNotEmpty() }
            ?.let { AIResourceManager.getToolByNames(it) }
            ?.let { builder.tools(*it.toTypedArray()) }

        return builder.build()
    }

    /**
     * 创建 Supervisor Agent
     *
     * Supervisor 负责协调多个子 Agent 工作，支持 SUMMARY 响应策略
     *
     * @param master Master 配置
     * @param workers 子 Worker 配置列表
     * @param chatModel 聊天模型
     */
    private fun createSupervisor(
        master: MasterConfig,
        workers: List<WorkerConfig>,
        chatModel: ChatModel,
        listener: AgentExecutionListener
    ): SupervisorAgent {
        val subAgents = workers.map { createWorker(it, chatModel) }.toTypedArray()
        val responseStrategy = enumValueOf<SupervisorResponseStrategy>(master.responseStrategy)
        return AgenticServices.supervisorBuilder()
            .name(master.name)
            .description(master.description)
            .chatModel(chatModel)
            .subAgents(*subAgents)
            .supervisorContext(master.instructions)
            .responseStrategy(responseStrategy)
//            .chatMemoryProvider(ChatMemoryManager.getInstance())
            .listener(listener)
            .errorHandler(listener)
            .build()
    }

    /**
     * 创建 Workflow Agent
     *
     * 支持多种工作流模式：
     * - SEQUENTIAL: 顺序执行子 Agent
     * - PARALLEL: 并行执行子 Agent
     * - LOOP: 循环执行子 Agent
     * - CONDITIONAL: 条件执行子 Agent
     *
     * @param master Master 配置
     * @param workers 子 Worker 配置列表
     * @param chatModel 聊天模型（非流式）
     * @param streamingChatModel 流式聊天模型
     */
    private fun createWorkflowAgent(
        master: MasterConfig,
        workers: List<WorkerConfig>,
        chatModel: ChatModel?,
        listener: AgentExecutionListener
    ): UntypedAgent {
        val subAgents = workers.map { createWorker(it, chatModel) }.toTypedArray()

        return when (master.mode) {

            MasterMode.SEQUENTIAL -> AgenticServices.sequenceBuilder()
                .name(master.name)
                .description(master.description)
                .subAgents(*subAgents)
                .listener(listener)
                .errorHandler(listener)
                .build()

            MasterMode.PARALLEL -> AgenticServices.parallelBuilder()
                .name(master.name)
                .description(master.description)
                .subAgents(*subAgents)
                .listener(listener)
                .errorHandler(listener)
                .build()

            MasterMode.LOOP -> AgenticServices.loopBuilder()
                .name(master.name)
                .description(master.description)
                .subAgents(*subAgents)
                .maxIterations(master.maxInvocations)
                .listener(listener)
                .errorHandler(listener)
                .build()

            MasterMode.CONDITIONAL -> AgenticServices.conditionalBuilder()
                .name(master.name)
                .description(master.description)
                .subAgents(*subAgents)
                .listener(listener)
                .errorHandler(listener)
                .build()

            else -> throw IllegalArgumentException("Unsupported master mode ${master.mode}")
        }
    }

    /**
     * 创建 Planner Agent
     *
     * Planner 动态规划任务执行步骤
     *
     * @param master Master 配置
     * @param workers 子 Worker 配置列表
     * @param chatModel 聊天模型（非流式）
     * @param streamingChatModel 流式聊天模型
     */
    private fun createPlanner(
        master: MasterConfig,
        workers: List<WorkerConfig>,
        chatModel: ChatModel?,
        listener: AgentExecutionListener
    ): UntypedAgent {
        val subAgents = workers.map { createWorker(it, chatModel) }.toTypedArray()
        return AgenticServices.plannerBuilder()
            .name(master.name)
            .description(master.description)
            .subAgents(*subAgents)
            .listener(listener)
            .errorHandler(listener)
            .build()
    }

    /**
     * 加载多个 Skill 并合并为 Skills 对象
     *
     * @param skillNames Skill 名称列表
     * @return 合并后的 Skills 对象
     */
    private fun loadSkills(skillNames: List<String>): Skills {
        val skillList = skillNames.mapNotNull {
            val resource = AIResourceManager.getResource(it) as? SkillResource
            resource?.getSkill()
        }

        return Skills.from(*skillList.toTypedArray())
    }

    /**
     * 根据名称加载 Command
     *
     * @param commandName Command 名称
     * @return CommandResource 或 null
     */
    private fun loadCommand(commandName: String): CommandResource? {
        return commandName.let {
            AIResourceManager.getResource(it) as? CommandResource
        }
    }

    private val toolsArgsErrorHandler: ToolArgumentsErrorHandler =
        ToolArgumentsErrorHandler { ex: Throwable?, context: ToolErrorContext? ->
            ToolErrorHandlerResult.text(ex?.message)
        }
}