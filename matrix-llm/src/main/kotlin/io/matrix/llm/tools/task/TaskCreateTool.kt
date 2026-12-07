package io.matrix.llm.tools.task

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolCommand
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import io.matrix.llm.tools.file.FileManager
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory

@Serializable
data class TaskCreateParams(
    @P("Work prompt for the durable task")
    val prompt: String,
    @P("Model to use for the task")
    val model: String? = null,
    @P("Workspace path; defaults to current workspace")
    val workspace: String? = null,
    @P("Task mode: agent, plan, or yolo")
    val mode: String? = null,
    @P("Allow shell commands")
    val allowShell: Boolean? = null,
    @P("Trust mode")
    val trustMode: Boolean? = null,
    @P("Auto approve")
    val autoApprove: Boolean? = null
) : ToolParams()

@Serializable
data class TaskInfo(
    @P("The unique task ID")
    val id: String,
    @P("Work prompt for the task")
    val prompt: String,
    @P("Current status of the task")
    val status: TaskStatus,
    @P("Task mode")
    val mode: TaskMode,
    @P("Workspace path")
    val workspace: String,
    @P("Owner of the task if assigned")
    val owner: String? = null,
    @P("Task IDs this task blocks")
    val blocks: List<String> = emptyList(),
    @P("Task IDs this task is blocked by")
    val blockedBy: List<String> = emptyList(),
    @P("Task result if completed")
    val result: String? = null,
    @P("Error message if failed")
    val error: String? = null,
    @P("Creation timestamp")
    val createdAt: String? = null
)

@Serializable
data class TaskCreateResult(
    @P("The created task information")
    val task: TaskInfo,
    @P("Summary message")
    val summary: String
) : ToolReturn()

class TaskCreateTool : ToolCommand<TaskCreateParams, TaskCreateResult>("task_create") {
    private val log = LoggerFactory.getLogger(TaskCreateTool::class.java)

    @Tool(
        name = "task_create",
        value = ["Create/enqueue a durable background task through TaskManager."]
    )
    override fun execute(params: TaskCreateParams): TaskCreateResult {
        try {
            require(params.prompt.isNotBlank()) { "prompt is required" }

            val workspace = params.workspace ?: FileManager.workDir
            val mode = TaskManager.parseMode(params.mode)

            val task = TaskManager.createTask(
                prompt = params.prompt,
                model = params.model,
                workspace = workspace,
                mode = mode,
                allowShell = params.allowShell ?: false,
                trustMode = params.trustMode ?: false,
                autoApprove = params.autoApprove ?: false
            )

            log.info("Created task: ${task.id}, mode: ${task.mode}")

            return TaskCreateResult(
                task = TaskInfo(
                    id = task.id,
                    prompt = task.prompt,
                    status = task.status,
                    mode = task.mode,
                    workspace = task.workspace,
                    owner = task.owner,
                    blocks = task.blocks,
                    blockedBy = task.blockedBy,
                    result = task.resultSummary,
                    error = task.error,
                    createdAt = task.createdAt.toString()
                ),
                summary = "Created task: ${task.id} (${task.mode})"
            )
        } catch (e: Exception) {
            log.error("Error creating task: {}", e.message, e)
            throw RuntimeException("Error creating task: ${e.message}", e)
        }
    }
}