package io.matrix.llm.tools.task

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolCommand
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory

@Serializable
data class TaskListParams(
    @P("Maximum number of tasks to return")
    val limit: Int = 20
) : ToolParams()

@Serializable
data class TaskListResult(
    @P("Summary message")
    val summary: String,
    @P("List of tasks")
    val tasks: List<TaskInfo>
) : ToolReturn()

class TaskListTool : ToolCommand<TaskListParams, TaskListResult>("task_list") {
    private val log = LoggerFactory.getLogger(TaskListTool::class.java)

    @Tool(
        name = "task_list",
        value = ["List recent durable tasks with status, linked thread/turn ids, and concise summaries."]
    )
    override fun execute(params: TaskListParams): TaskListResult {
        try {
            val tasks = TaskManager.listTasks(params.limit.coerceIn(1, 100))

            val taskInfos = tasks.map { task ->
                TaskInfo(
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
                )
            }

            log.info("Listed ${taskInfos.size} tasks")
            return TaskListResult(
                summary = "${taskInfos.size} durable task(s)",
                tasks = taskInfos
            )
        } catch (e: Exception) {
            log.error("Error listing tasks: {}", e.message, e)
            throw RuntimeException("Error listing tasks: ${e.message}", e)
        }
    }
}