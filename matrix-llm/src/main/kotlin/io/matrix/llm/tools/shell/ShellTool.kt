package io.matrix.llm.tools.shell

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolCommand
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory
import java.nio.file.Path

// 工具执行结果类
@Serializable
data class ShellResult(
    @P("The search result as a formatted string")
    val content: String
) : ToolReturn()

// 工具参数类
@Serializable
data class ShellParams(
    @P("The command to execute in the shell")
    val command: String,
    @P("Restart the shell session before executing the command")
    val restart: Boolean? = false
) : ToolParams()

class ShellTool : ToolCommand<ShellParams, ShellResult>("shell") {
    private val log = LoggerFactory.getLogger(ShellTool::class.java)

    companion object {
        const val DEFAULT_TOOL_DESCRIPTION =
            "Execute a shell command inside a persistent session. Before running a command, confirm the working directory is correct (e.g., inspect with `ls` or `pwd`) and ensure any parent directories exist. Prefer absolute paths and quote paths containing spaces, such as `cd \"/path/with spaces\"`. Chain multiple commands with `&&` or `;` instead of embedding newlines. Avoid unnecessary `cd` usage unless explicitly required so the session remains stable. Outputs may be truncated when they become very large, and long running commands will be terminated once their configured timeout elapses."
    }

    private val sessionManager: ShellManager

    init {
        // 创建默认的会话管理器
        val workspaceRoot = Path.of(System.getProperty("user.dir"))
        sessionManager = ShellManager.Companion.builder()
            .workspaceRoot(workspaceRoot)
            .build()

        // 初始化会话
        val config = mutableMapOf<String, Any>()
        sessionManager.initialize(config)
    }

    // 执行 shell 命令的工具方法
    @Tool(
        name = "shell",
        value = [DEFAULT_TOOL_DESCRIPTION]
    )
    override fun execute(params: ShellParams): ShellResult {
        try {
            val command = params.command
            val restart = params.restart ?: false

            // 创建配置对象
            val config = mutableMapOf<String, Any>()

            // 处理重启请求
            if (restart) {
                log.info("Restarting shell session as requested.")
                sessionManager.restartSession(config)
                if (command == null || command.trim().isEmpty()) {
                    return ShellResult("Shell session restarted successfully.")
                }
            }

            // 执行命令
            if (command == null || command.trim().isEmpty()) {
                return ShellResult("Error: Command cannot be empty.")
            }

            log.info("Executing shell command: {}", command)
            val result = sessionManager.executeCommand(command, config)

            // 格式化输出
            return ShellResult(formatResult(result))

        } catch (e: Exception) {
            log.error("Shell command execution failed unexpectedly.", e)
            return ShellResult("Error: ${e.message}")
        }
    }

    private fun formatResult(result: ShellManager.CommandResult): String {
        val outputBuilder = StringBuilder()

        // 处理超时
        if (result.timedOut) {
            outputBuilder.append("Error: Command timed out.")
            return outputBuilder.toString()
        }

        // 添加标准输出/错误
        val output = result.output
        outputBuilder.append(if (output.isEmpty()) "<no output>" else output)

        // 添加截断信息
        if (result.truncatedByLines) {
            outputBuilder.append(
                String.format(
                    "\n\n... Output truncated at %d lines (observed %d).",
                    sessionManager.getMaxOutputLines(),
                    result.totalLines
                )
            )
        }
        if (result.truncatedByBytes && sessionManager.getMaxOutputBytes() != null) {
            outputBuilder.append(
                String.format(
                    "\n\n... Output truncated at %d bytes (observed %d).",
                    sessionManager.getMaxOutputBytes(),
                    result.totalBytes
                )
            )
        }

        // 为非零退出码添加退出码
        if (result.exitCode != null && result.exitCode != 0) {
            outputBuilder.append("\n\nExit code: ").append(result.exitCode)
        }

        return outputBuilder.toString()
    }

    override fun postExecute() {
        try {
            val config = mutableMapOf<String, Any>()
            sessionManager.cleanup(config)
        } catch (e: Exception) {
            log.error("Error during shell session cleanup: {}", e.message, e)
        }
    }
}