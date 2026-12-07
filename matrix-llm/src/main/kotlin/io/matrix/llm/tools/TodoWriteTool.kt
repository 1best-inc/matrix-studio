package io.matrix.llm.tools

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import org.slf4j.LoggerFactory
import java.util.concurrent.ConcurrentHashMap

enum class TodoStatus {
    PENDING, IN_PROGRESS, COMPLETED
}

data class TodoItem(
    @P("The content/description of the todo item in imperative form (e.g., 'Run tests')")
    val content: String,
    @P("Current status of the item (pending, in_progress, completed)")
    val status: TodoStatus,
    @P("Active form description in present continuous (e.g., 'Running tests') - optional")
    val activeForm: String = ""
)

data class TodoWriteParams(
    @P("List of todo items. Each item must have: content (imperative form, e.g. 'Run tests'), status (pending|in_progress|completed)")
    val todos: List<TodoItem>
) : ToolParams()

data class TodoWriteResult(
    @P("Success status of the operation")
    val success: Boolean,
    @P("Message about the operation result")
    val message: String,
    @P("Number of todo items processed")
    val todoCount: Int?
) : ToolReturn() {
    companion object {
        fun success(message: String, todoCount: Int): TodoWriteResult {
            return TodoWriteResult(true, message, todoCount)
        }

        fun error(message: String): TodoWriteResult {
            return TodoWriteResult(false, "Error: $message", null)
        }
    }

    fun getDisplayMessage(): String {
        return message
    }
}

class TodoWriteTool : ToolCommand<TodoWriteParams, TodoWriteResult>("todo_write") {
    private val log = LoggerFactory.getLogger(TodoWriteTool::class.java)
    private val todosMap = ConcurrentHashMap<String, List<TodoItem>>()

    @Tool(
        name = "todo_write",
        value = ["Use this tool to create and manage a structured task list for your current coding session. Each todo item requires: content (imperative form), status (pending|in_progress|completed)."]
    )
    override fun execute(params: TodoWriteParams): TodoWriteResult {
        try {
            // Validate todos
            val validationError = validateTodos(params.todos)
            if (validationError != null) {
                return validationError
            }

            // Store todos in memory (simulating state management)
            val sessionId = "session-${System.currentTimeMillis()}"
            todosMap[sessionId] = params.todos

            log.info("Updated todo list for session $sessionId: ${params.todos.size} items")

            // Generate summary message
            val pendingCount = params.todos.count { it.status == TodoStatus.PENDING }
            val inProgressCount = params.todos.count { it.status == TodoStatus.IN_PROGRESS }
            val completedCount = params.todos.count { it.status == TodoStatus.COMPLETED }
            
            val message = "任务列表已更新: 待执行($pendingCount) | 进行中($inProgressCount) | 已完成($completedCount)"
            
            return TodoWriteResult.success(message, params.todos.size)
        } catch (e: Exception) {
            log.error("Error writing todo list: {}", e.message, e)
            return TodoWriteResult.error("Failed to update todos - ${e.message}")
        }
    }

    private fun validateTodos(todos: List<TodoItem>?): TodoWriteResult? {
        if (todos == null) {
            return TodoWriteResult.error("Todos cannot be null")
        }

        for (i in todos.indices) {
            val item = todos[i]

            if (item == null) {
                return TodoWriteResult.error("Task at index $i is null")
            }

            if (item.content.isBlank()) {
                return TodoWriteResult.error("Task at index $i has empty or blank content. All tasks must have meaningful content.")
            }

            if (item.status == null) {
                return TodoWriteResult.error("Task at index $i has null status. Status must be one of: pending, in_progress, completed")
            }
        }

        return null
    }
}