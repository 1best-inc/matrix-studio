package io.matrix.llm.tools.task

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolCommand
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory

/**
 * 更新任务（整合 task_stop 功能）
 * 
 * 支持的操作：
 * - 更新状态（pending, in_progress, completed, failed, cancelled）
 * - 更新所有者
 * - 管理依赖关系（addBlocks, addBlockedBy, removeBlocks, removeBlockedBy）
 * - 设置结果或错误信息
 */
@Serializable
data class TaskUpdateParams(
    @P("The ID of the task to update")
    val taskId: String,
    @P("New status: pending, in_progress, completed, failed, cancelled (or queued, running)")
    val status: String? = null,
    @P("New owner for the task")
    val owner: String? = null,
    @P("Task IDs to add to blocks list (this task blocks these tasks)")
    val addBlocks: List<String>? = null,
    @P("Task IDs to add to blockedBy list (this task is blocked by these tasks)")
    @Suppress("PropertyName")
    val addBlockedBy: List<String>? = null,
    @P("Task IDs to remove from blocks list")
    val removeBlocks: List<String>? = null,
    @P("Task IDs to remove from blockedBy list")
    @Suppress("PropertyName")
    val removeBlockedBy: List<String>? = null,
    @P("Result message if status is completed")
    val result: String? = null,
    @P("Error message if status is failed")
    val error: String? = null
) : ToolParams()

@Serializable
data class StatusChange(
    @P("Previous status")
    val from: TaskStatus,
    @P("New status")
    val to: TaskStatus
)

@Serializable
data class TaskUpdateResult(
    @P("Whether the update was successful")
    val success: Boolean,
    @P("The ID of the updated task")
    val taskId: String,
    @P("Summary message")
    val summary: String,
    @P("List of fields that were updated")
    val updatedFields: List<String> = emptyList(),
    @P("Status change details if status was updated")
    val statusChange: StatusChange? = null,
    @P("Previous status if task was stopped")
    val previousStatus: TaskStatus? = null
) : ToolReturn()

class TaskUpdateTool : ToolCommand<TaskUpdateParams, TaskUpdateResult>("task_update") {
    private val log = LoggerFactory.getLogger(TaskUpdateTool::class.java)

    @Tool(
        name = "task_update",
        value = ["Update a task's properties including status, owner, and dependencies. Use status='cancelled' to stop a task."]
    )
    override fun execute(params: TaskUpdateParams): TaskUpdateResult {
        try {
            require(params.taskId.isNotBlank()) { "task_id is required" }

            val existingTask = TaskManager.getTask(params.taskId)
            if (existingTask == null) {
                return TaskUpdateResult(
                    success = false,
                    taskId = params.taskId,
                    summary = "Task not found: ${params.taskId}"
                )
            }

            // 处理停止任务的逻辑（status=cancelled）
            if (params.status != null) {
                val newStatus = TaskManager.parseStatus(params.status)
                if (newStatus == TaskStatus.CANCELLED && 
                    existingTask.status != TaskStatus.CANCELLED &&
                    existingTask.status != TaskStatus.COMPLETED) {
                    
                    val cancelled = TaskManager.cancelTask(params.taskId)
                    if (cancelled != null) {
                        log.info("Stopped task: ${params.taskId}")
                        return TaskUpdateResult(
                            success = true,
                            taskId = params.taskId,
                            summary = "Cancelled task: ${params.taskId}",
                            updatedFields = listOf("status"),
                            statusChange = StatusChange(from = existingTask.status, to = TaskStatus.CANCELLED),
                            previousStatus = existingTask.status
                        )
                    }
                }
            }

            val updatedFields = mutableListOf<String>()
            var statusChange: StatusChange? = null

            var newStatus: TaskStatus? = null
            if (params.status != null) {
                newStatus = TaskManager.parseStatus(params.status)
                if (newStatus != existingTask.status) {
                    statusChange = StatusChange(from = existingTask.status, to = newStatus)
                    updatedFields.add("status")
                }
            }

            var newOwner: String? = null
            if (params.owner != null && params.owner != existingTask.owner) {
                newOwner = params.owner
                updatedFields.add("owner")
            }

            var newBlocks = existingTask.blocks.toMutableList()
            params.addBlocks?.forEach { blockId ->
                if (blockId !in newBlocks) {
                    newBlocks.add(blockId)
                    if ("blocks" !in updatedFields) updatedFields.add("blocks")
                }
            }
            params.removeBlocks?.forEach { blockId ->
                if (blockId in newBlocks) {
                    newBlocks.remove(blockId)
                    if ("blocks" !in updatedFields) updatedFields.add("blocks")
                }
            }

            var newBlockedBy = existingTask.blockedBy.toMutableList()
            params.addBlockedBy?.forEach { blockerId ->
                if (blockerId !in newBlockedBy) {
                    newBlockedBy.add(blockerId)
                    if ("blockedBy" !in updatedFields) updatedFields.add("blockedBy")
                }
            }
            params.removeBlockedBy?.forEach { blockerId ->
                if (blockerId in newBlockedBy) {
                    newBlockedBy.remove(blockerId)
                    if ("blockedBy" !in updatedFields) updatedFields.add("blockedBy")
                }
            }

            val updated = TaskManager.updateTask(
                taskId = params.taskId,
                status = newStatus,
                owner = newOwner,
                resultSummary = params.result,
                error = params.error,
                blocks = if (newBlocks != existingTask.blocks) newBlocks else null,
                blockedBy = if (newBlockedBy != existingTask.blockedBy) newBlockedBy else null
            )

            if (updated != null) {
                log.info("Updated task: ${params.taskId}, fields: ${updatedFields.joinToString(", ")}")
            }

            return TaskUpdateResult(
                success = updated != null,
                taskId = params.taskId,
                summary = if (updated != null) "Updated task: ${params.taskId}" else "Failed to update task",
                updatedFields = updatedFields,
                statusChange = statusChange,
                previousStatus = null
            )
        } catch (e: Exception) {
            log.error("Error updating task: {}", e.message, e)
            return TaskUpdateResult(
                success = false,
                taskId = params.taskId,
                summary = "Error updating task: ${e.message}"
            )
        }
    }
}