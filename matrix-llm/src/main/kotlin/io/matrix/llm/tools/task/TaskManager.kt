package io.matrix.llm.tools.task

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import org.slf4j.LoggerFactory
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

object TaskManager {
    private val log = LoggerFactory.getLogger(TaskManager::class.java)

    private val mapper = ObjectMapper().registerKotlinModule()
    private val tasksDir: Path = resolveTasksDir()
    private val queuePath: Path = tasksDir.resolve("queue.json")

    internal val taskCounter = AtomicInteger(0)
    internal val tasks = ConcurrentHashMap<String, Task>()
    private val taskQueue = ArrayDeque<String>()

    init {
        loadState()
    }

    private fun resolveTasksDir(): Path {
        val deepseekDir = System.getenv("CLAUDE_TASKS_DIR")?.takeIf { it.isNotBlank() }
            ?: (System.getProperty("user.home") + "/.claude/tasks")
        return Path.of(deepseekDir)
    }

    private fun loadState() {
        try {
            Files.createDirectories(tasksDir)
            var loadedCount = 0
            var recoveredCount = 0

            if (tasksDir.toFile().exists()) {
                Files.list(tasksDir).use { stream ->
                    stream.filter { it.toString().endsWith(".json") && it.fileName.toString() != "queue.json" }
                        .forEach { file ->
                            try {
                                val content = file.toFile().readText()
                                val task: Task = mapper.readValue(content)
                                if (task.status == TaskStatus.RUNNING) {
                                    val recovered = task.copy(
                                        status = TaskStatus.QUEUED,
                                        startedAt = null,
                                        endedAt = null,
                                        durationMs = null,
                                        timeline = task.timeline + TaskTimelineEntry(
                                            kind = "recovered",
                                            summary = "Recovered from restart and re-queued"
                                        )
                                    )
                                    tasks[task.id] = recovered
                                    persistTask(recovered)
                                    recoveredCount++
                                } else {
                                    tasks[task.id] = task
                                }
                                loadedCount++
                            } catch (e: Exception) {
                                log.warn("Failed to load task from {}: {}", file, e.message)
                            }
                        }
                }
            }

            if (queuePath.toFile().exists()) {
                try {
                    val content = queuePath.toFile().readText()
                    val queueFile: QueueFile = mapper.readValue(content)
                    taskQueue.clear()
                    taskQueue.addAll(queueFile.queue.filter { id ->
                        tasks[id]?.status == TaskStatus.QUEUED
                    })
                    val knownIds = taskQueue.toSet()
                    tasks.values.filter { it.status == TaskStatus.QUEUED && it.id !in knownIds }
                        .sortedBy { it.createdAt }
                        .forEach { taskQueue.addLast(it.id) }
                } catch (e: Exception) {
                    log.warn("Failed to load queue: {}", e.message)
                }
            }

            val maxCounter = tasks.values
                .mapNotNull { task ->
                    task.id.substringAfterLast("-").toIntOrNull()
                }
                .maxOrNull() ?: 0
            taskCounter.set(maxCounter)

            log.info("Loaded {} tasks ({} recovered from running state), queue size: {}",
                loadedCount, recoveredCount, taskQueue.size)
        } catch (e: Exception) {
            log.error("Failed to load task state: {}", e.message, e)
        }
    }

    private fun persistTask(task: Task) {
        try {
            val path = tasksDir.resolve("${task.id}.json")
            val tempPath = tasksDir.resolve(".${task.id}.json.tmp")
            val content = mapper.writeValueAsString(task)
            tempPath.toFile().writeText(content)
            Files.move(tempPath, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } catch (e: Exception) {
            log.error("Failed to persist task {}: {}", task.id, e.message, e)
        }
    }

    private fun persistQueue() {
        try {
            val tempPath = tasksDir.resolve(".queue.json.tmp")
            val queueFile = QueueFile(queue = taskQueue.toList())
            val content = mapper.writeValueAsString(queueFile)
            tempPath.toFile().writeText(content)
            Files.move(tempPath, queuePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } catch (e: Exception) {
            log.error("Failed to persist queue: {}", e.message, e)
        }
    }

    private fun deleteTaskFile(taskId: String) {
        try {
            val path = tasksDir.resolve("$taskId.json")
            Files.deleteIfExists(path)
        } catch (e: Exception) {
            log.warn("Failed to delete task file {}: {}", taskId, e.message)
        }
    }

    fun parseStatus(status: String): TaskStatus {
        return when (status.lowercase()) {
            "queued" -> TaskStatus.QUEUED
            "pending" -> TaskStatus.QUEUED
            "running" -> TaskStatus.RUNNING
            "completed" -> TaskStatus.COMPLETED
            "failed" -> TaskStatus.FAILED
            "cancelled", "canceled" -> TaskStatus.CANCELLED
            else -> throw IllegalArgumentException("Invalid status: $status")
        }
    }

    fun parseMode(mode: String?): TaskMode {
        return when (mode?.lowercase()) {
            "plan" -> TaskMode.PLAN
            "yolo" -> TaskMode.YOLO
            else -> TaskMode.AGENT
        }
    }

    fun createTask(
        prompt: String,
        model: String? = null,
        workspace: String = "",
        mode: TaskMode = TaskMode.AGENT,
        allowShell: Boolean = false,
        trustMode: Boolean = false,
        autoApprove: Boolean = false
    ): Task {
        val id = "task-${Instant.now().toEpochMilli()}-${taskCounter.incrementAndGet()}"
        val task = Task(
            id = id,
            prompt = prompt,
            model = model,
            workspace = workspace,
            mode = mode,
            allowShell = allowShell,
            trustMode = trustMode,
            autoApprove = autoApprove,
            status = TaskStatus.QUEUED
        )
        tasks[id] = task
        taskQueue.addLast(id)
        addTimelineEntry(id, "task_created", "Task created")
        persistTask(task)
        persistQueue()
        log.info("Created task: $id, prompt: ${prompt.take(50)}...")
        return task
    }

    fun getTask(taskId: String): Task? {
        return tasks[taskId]
    }

    fun listTasks(limit: Int = 20, status: TaskStatus? = null): List<Task> {
        return tasks.values
            .filter { status == null || it.status == status }
            .sortedByDescending { it.createdAt }
            .take(limit)
    }

    fun getTaskCounts(): Map<TaskStatus, Int> {
        return TaskStatus.entries.associateWith { status ->
            tasks.values.count { it.status == status }
        }
    }

    fun getQueuedTaskIds(): List<String> {
        return taskQueue.toList()
    }

    fun peekQueue(): String? {
        return taskQueue.firstOrNull()
    }

    fun pollQueue(): String? {
        val taskId = taskQueue.removeFirstOrNull()
        persistQueue()
        return taskId
    }

    fun updateTask(
        taskId: String,
        status: TaskStatus? = null,
        owner: String? = null,
        resultSummary: String? = null,
        error: String? = null,
        blocks: List<String>? = null,
        blockedBy: List<String>? = null,
        threadId: String? = null,
        turnId: String? = null
    ): Task? {
        val existing = tasks[taskId] ?: return null

        val now = Instant.now()
        val durationMs = if (status != null && existing.startedAt != null && status in listOf(TaskStatus.COMPLETED, TaskStatus.FAILED, TaskStatus.CANCELLED)) {
            now.toEpochMilli() - existing.startedAt.toEpochMilli()
        } else {
            existing.durationMs
        }

        val updated = existing.copy(
            status = status ?: existing.status,
            owner = owner ?: existing.owner,
            resultSummary = resultSummary ?: existing.resultSummary,
            error = error ?: existing.error,
            blocks = blocks ?: existing.blocks,
            blockedBy = blockedBy ?: existing.blockedBy,
            threadId = threadId ?: existing.threadId,
            turnId = turnId ?: existing.turnId,
            startedAt = if (status == TaskStatus.RUNNING && existing.startedAt == null)
                now else existing.startedAt,
            endedAt = if (status in listOf(TaskStatus.COMPLETED, TaskStatus.FAILED, TaskStatus.CANCELLED) && existing.endedAt == null)
                now else existing.endedAt,
            durationMs = durationMs
        )

        tasks[taskId] = updated

        if (status != null && status != existing.status) {
            addTimelineEntry(taskId, "status_change", "Status changed to ${status.name}")
            if (status == TaskStatus.COMPLETED || status == TaskStatus.FAILED || status == TaskStatus.CANCELLED) {
                taskQueue.remove(taskId)
                persistQueue()
            }
        }

        persistTask(updated)
        log.info("Updated task: $taskId, status: ${updated.status}")
        return updated
    }

    fun cancelTask(taskId: String): Task? {
        return updateTask(taskId, status = TaskStatus.CANCELLED)
    }

    fun deleteTask(taskId: String): Boolean {
        val removed = tasks.remove(taskId)
        if (removed != null) {
            taskQueue.remove(taskId)
            deleteTaskFile(taskId)
            persistQueue()
            log.info("Deleted task: $taskId")
        }
        return removed != null
    }

    fun startTask(taskId: String): Task? {
        val task = updateTask(taskId, status = TaskStatus.RUNNING)
        if (task != null) {
            addTimelineEntry(taskId, "task_started", "Task started")
        }
        return task
    }

    fun completeTask(taskId: String, resultSummary: String): Task? {
        val task = updateTask(taskId, status = TaskStatus.COMPLETED, resultSummary = resultSummary)
        if (task != null) {
            addTimelineEntry(taskId, "task_completed", "Task completed")
        }
        return task
    }

    fun failTask(taskId: String, error: String): Task? {
        val task = updateTask(taskId, status = TaskStatus.FAILED, error = error)
        if (task != null) {
            addTimelineEntry(taskId, "task_failed", "Task failed: $error")
        }
        return task
    }

    fun addBlocker(taskId: String, blockerId: String): Task? {
        val task = tasks[taskId] ?: return null
        if (blockerId !in task.blockedBy) {
            return updateTask(taskId, blockedBy = task.blockedBy + blockerId)
        }
        return task
    }

    fun removeBlocker(taskId: String, blockerId: String): Task? {
        val task = tasks[taskId] ?: return null
        return updateTask(taskId, blockedBy = task.blockedBy - blockerId)
    }

    fun addToolCall(taskId: String, toolCall: TaskToolCallSummary): Task? {
        val task = tasks[taskId] ?: return null
        val updated = task.copy(toolCalls = task.toolCalls + toolCall)
        tasks[taskId] = updated
        persistTask(updated)
        return updated
    }

    fun updateToolCall(taskId: String, toolCallId: String, status: TaskToolStatus, outputSummary: String? = null): Task? {
        val task = tasks[taskId] ?: return null
        val updatedToolCalls = task.toolCalls.map { tc ->
            if (tc.id == toolCallId) {
                tc.copy(
                    status = status,
                    endedAt = Instant.now(),
                    durationMs = Instant.now().toEpochMilli() - tc.startedAt.toEpochMilli(),
                    outputSummary = outputSummary ?: tc.outputSummary
                )
            } else tc
        }
        val updated = task.copy(toolCalls = updatedToolCalls)
        tasks[taskId] = updated
        persistTask(updated)
        return updated
    }

    fun addTimelineEntry(taskId: String, kind: String, summary: String, detailPath: String? = null): Task? {
        val task = tasks[taskId] ?: return null
        val entry = TaskTimelineEntry(
            timestamp = Instant.now(),
            kind = kind,
            summary = summary,
            detailPath = detailPath
        )
        val updated = task.copy(timeline = task.timeline + entry)
        tasks[taskId] = updated
        persistTask(updated)
        return updated
    }

    fun linkThread(taskId: String, threadId: String, turnId: String): Task? {
        val task = updateTask(taskId, threadId = threadId, turnId = turnId)
        if (task != null) {
            addTimelineEntry(taskId, "thread_linked", "Linked to thread: $threadId, turn: $turnId")
        }
        return task
    }
}

enum class TaskStatus {
    QUEUED, RUNNING, COMPLETED, FAILED, CANCELLED
}

data class TaskToolCallSummary(
    val id: String,
    val name: String,
    val status: TaskToolStatus = TaskToolStatus.RUNNING,
    val startedAt: Instant = Instant.now(),
    val endedAt: Instant? = null,
    val durationMs: Long? = null,
    val inputSummary: String? = null,
    val outputSummary: String? = null,
    val detailPath: String? = null
)

enum class TaskMode {
    AGENT, PLAN, YOLO
}

@JsonIgnoreProperties(ignoreUnknown = true)
data class Task(
    val id: String,
    val prompt: String,
    val model: String? = null,
    val workspace: String = "",
    val mode: TaskMode = TaskMode.AGENT,
    val allowShell: Boolean = false,
    val trustMode: Boolean = false,
    val autoApprove: Boolean = false,
    val status: TaskStatus = TaskStatus.QUEUED,
    val createdAt: Instant = Instant.now(),
    val startedAt: Instant? = null,
    val endedAt: Instant? = null,
    val durationMs: Long? = null,
    val resultSummary: String? = null,
    val resultDetailPath: String? = null,
    val error: String? = null,
    val owner: String? = null,
    val blocks: List<String> = emptyList(),
    val blockedBy: List<String> = emptyList(),
    val threadId: String? = null,
    val turnId: String? = null,
    val toolCalls: List<TaskToolCallSummary> = emptyList(),
    val timeline: List<TaskTimelineEntry> = emptyList(),
    val metadata: Map<String, Any>? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class QueueFile(
    val queue: List<String> = emptyList()
)

data class TaskTimelineEntry(
    val timestamp: Instant = Instant.now(),
    val kind: String,
    val summary: String,
    val detailPath: String? = null
)

enum class TaskToolStatus {
    RUNNING, SUCCESS, FAILED, CANCELLED
}