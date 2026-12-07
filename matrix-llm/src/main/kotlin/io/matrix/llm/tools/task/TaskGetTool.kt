package io.matrix.llm.tools.task

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolCommand
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory

/**
 * 获取任务详情（整合 task_output 功能）
 * 
 * 返回任务详细信息，包括：
 * - 基本信息（ID、prompt、status、mode）
 * - 配置信息（workspace、model、allowShell 等）
 * - 运行时信息（owner、blockedBy、blocks）
 * - 结果信息（result、error、timeline）
 */
@Serializable
data class TaskGetParams(
    @P("Full task id or unambiguous prefix")
    val taskId: String
) : ToolParams()

@Serializable
data class TaskDetail(
    @P("The unique task ID")
    val id: String,
    @P("Work prompt for the task")
    val prompt: String,
    @P("Current status")
    val status: TaskStatus,
    @P("Task mode")
    val mode: TaskMode,
    @P("Workspace path")
    val workspace: String,
    @P("Model used")
    val model: String?,
    @P("Allow shell")
    val allowShell: Boolean,
    @P("Trust mode")
    val trustMode: Boolean,
    @P("Auto approve")
    val autoApprove: Boolean,
    @P("Owner")
    val owner: String?,
    @P("Tasks this task blocks")
    val blocks: List<String>,
    @P("Tasks this task is blocked by")
    val blockedBy: List<String>,
    @P("Task result summary")
    val result: String?,
    @P("Error message if failed")
    val error: String?,
    @P("Creation timestamp")
    val createdAt: String?,
    @P("Started timestamp")
    val startedAt: String?,
    @P("Completed timestamp")
    val completedAt: String?,
    @P("Duration in milliseconds")
    val durationMs: Long?,
    @P("Task timeline/events")
    val timeline: List<TimelineEntry> = emptyList()
)

@Serializable
data class TimelineEntry(
    @P("Event timestamp")
    val timestamp: String,
    @P("Event kind")
    val kind: String,
    @P("Event summary")
    val summary: String
)

@Serializable
data class TaskGetResult(
    @P("Retrieval status: success, not_found, running, queued, cancelled")
    val retrievalStatus: String,
    @P("Task details if found")
    val task: TaskDetail?,
    @P("Summary message")
    val summary: String
) : ToolReturn()

class TaskGetTool : ToolCommand<TaskGetParams, TaskGetResult>("task_get") {
    private val log = LoggerFactory.getLogger(TaskGetTool::class.java)

    @Tool(
        name = "task_get",
        value = ["Get detailed information about a durable task, including timeline, status, and results."]
    )
    override fun execute(params: TaskGetParams): TaskGetResult {
        try {
            require(params.taskId.isNotBlank()) { "task_id is required" }

            val task = TaskManager.getTask(params.taskId)
            if (task == null) {
                return TaskGetResult(
                    retrievalStatus = "not_found",
                    task = null,
                    summary = "Task not found: ${params.taskId}"
                )
            }

            val retrievalStatus = when (task.status) {
                TaskStatus.COMPLETED -> "success"
                TaskStatus.FAILED -> "success"
                TaskStatus.RUNNING -> "running"
                TaskStatus.QUEUED -> "queued"
                TaskStatus.CANCELLED -> "cancelled"
            }

            val taskDetail = TaskDetail(
                id = task.id,
                prompt = task.prompt,
                status = task.status,
                mode = task.mode,
                workspace = task.workspace,
                model = task.model,
                allowShell = task.allowShell,
                trustMode = task.trustMode,
                autoApprove = task.autoApprove,
                owner = task.owner,
                blocks = task.blocks,
                blockedBy = task.blockedBy,
                result = task.resultSummary,
                error = task.error,
                createdAt = task.createdAt.toString(),
                startedAt = task.startedAt?.toString(),
                completedAt = task.endedAt?.toString(),
                durationMs = task.durationMs,
                timeline = task.timeline.map {
                    TimelineEntry(
                        timestamp = it.timestamp.toString(),
                        kind = it.kind,
                        summary = it.summary
                    )
                }
            )

            val summary = when (task.status) {
                TaskStatus.COMPLETED -> "Task completed: ${task.id}"
                TaskStatus.FAILED -> "Task failed: ${task.id} - ${task.error ?: "Unknown error"}"
                TaskStatus.RUNNING -> "Task running: ${task.id}"
                TaskStatus.QUEUED -> "Task queued: ${task.id}"
                TaskStatus.CANCELLED -> "Task cancelled: ${task.id}"
            }

            log.info("Retrieved task: ${params.taskId}, status: ${task.status}")
            return TaskGetResult(
                retrievalStatus = retrievalStatus,
                task = taskDetail,
                summary = summary
            )
        } catch (e: Exception) {
            log.error("Error retrieving task: {}", e.message, e)
            return TaskGetResult(
                retrievalStatus = "error",
                task = null,
                summary = "Error retrieving task: ${e.message}"
            )
        }
    }
}