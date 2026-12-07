package io.matrix.llm.tools.shell

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolCommand
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import io.matrix.llm.tools.file.FileManager
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

@Serializable
data class BashCommandResult(
    @P("The standard output of the command")
    val stdout: String,
    @P("The standard error output of the command")
    val stderr: String,
    @P("The exit code of the command")
    val exitCode: Int,
    @P("Whether the command was interrupted due to timeout")
    val interrupted: Boolean,
    @P("Whether no output is expected for this command")
    val noOutputExpected: Boolean = false
) : ToolReturn()

@Serializable
data class BashParams(
    @P("The shell command to execute")
    val command: String,
    @P("Timeout in milliseconds for the command (default: 60000)")
    val timeout: Int? = null,
    @P("Working directory for the command")
    val workingDirectory: String = FileManager.workDir
) : ToolParams()

class BashTool : ToolCommand<BashParams, BashCommandResult>("bash") {
    private val log = LoggerFactory.getLogger(BashTool::class.java)

    /** 安全命令白名单 - 仅允许以下命令 */
    private val ALLOWED_COMMANDS = setOf(
        // 文件读取
        "cat", "head", "tail",
        // 目录列表
        "ls", "tree",
        // Git 只读操作
        "git", "git status", "git log", "git diff", "git show",
        // 构建工具（编译验证）
        "mvn", "gradle", "./gradlew", "npm", "go",
        // 语义中性命令
        "echo", "printf"
    )

    /** 验证命令是否在白名单中 */
    private fun validateCommand(command: String): String? {
        val cmd = command.trim().lowercase()
        
        // 检查白名单（前缀匹配）
        for (allowed in ALLOWED_COMMANDS) {
            if (cmd.startsWith(allowed)) {
                return null // 允许执行
            }
        }

        // 白名单之外的命令全部拒绝
        return "Command not allowed: '$command'. Only the following commands are permitted: ${ALLOWED_COMMANDS.joinToString(", ")}"
    }

    @Tool(
        name = "bash",
        value = ["Execute shell commands. ONLY THE FOLLOWING commands are ALLOWED:",
                 "  - File reading: cat, head, tail",
                 "  - Directory listing: ls, tree",
                 "  - Git read-only: git status/log/diff/show",
                 "  - Build tools: mvn, gradle, ./gradlew, npm, go",
                 "  - Neutral: echo, printf",
                 "ALL OTHER commands are FORBIDDEN by default."]
    )
    override fun execute(params: BashParams): BashCommandResult {
        try {
            val command = params.command

            if (command.isNullOrEmpty()) {
                return BashCommandResult("", "Command is required", -1, false)
            }

            val validationError = validateCommand(command)
            if (validationError != null) {
                log.warn("Command rejected: {}", command)
                return BashCommandResult("", validationError, -1, false)
            }

            log.info("Executing bash command: {}", command)

            val processBuilder = ProcessBuilder("bash", "-c", command)
            processBuilder.redirectErrorStream(true)
            
            val workDir = FileManager.workDir
            if (workDir.isNotEmpty()) {
                processBuilder.directory(File(workDir))
            }

            val process = processBuilder.start()
            val timeoutMs = params.timeout ?: 60000
            val interrupted = AtomicBoolean(false)

            val output = StringBuilder()
            Thread {
                BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        output.append(line).append("\n")
                    }
                }
            }.start()

            val completed = process.waitFor(timeoutMs.toLong(), TimeUnit.MILLISECONDS)
            if (!completed) {
                process.destroy()
                interrupted.set(true)
            }

            val exitCode = if (completed) process.exitValue() else -1
            val noOutputExpected = isSilentCommand(command)

            return BashCommandResult(output.toString().trim(), "", exitCode, interrupted.get(), noOutputExpected)

        } catch (e: Exception) {
            log.error("Error executing bash command: {}", e.message, e)
            return BashCommandResult("", "Error: ${e.message}", -1, false)
        }
    }

    private fun isSilentCommand(command: String): Boolean {
        val silentCommands = setOf("mkdir", "rmdir", "touch", "ln", "chmod", "chown", "chgrp")
        val baseCmd = command.trim().split("\\s+".toRegex())[0].lowercase()
        return silentCommands.contains(baseCmd)
    }
}
