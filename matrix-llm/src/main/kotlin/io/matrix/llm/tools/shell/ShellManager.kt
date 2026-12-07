package io.matrix.llm.tools.shell

import org.slf4j.LoggerFactory
import java.io.*
import java.nio.file.Files
import java.nio.file.Path
import java.util.*
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

/**
 * Manages shell sessions and command execution.
 * Provides persistent shell execution capabilities with state preservation.
 */
class ShellManager private constructor(builder: Builder) {
    private val log = LoggerFactory.getLogger(ShellManager::class.java)
    private val workspaceRoot: Path?
    private val useTemporaryWorkspace: Boolean
    private val startupCommands: List<String>
    private val shutdownCommands: List<String>
    private val commandTimeout: Long
    private val startupTimeout: Long
    private val terminationTimeout: Long
    private val maxOutputLines: Int
    private val maxOutputBytes: Long?
    private val shellCommand: List<String>
    private val environment: Map<String, String>
    private val redactionRules: List<RedactionRule>

    companion object {
        private const val DONE_MARKER_PREFIX = "__LC_SHELL_DONE__"
        private const val SESSION_INSTANCE_CONTEXT_KEY = "_SHELL_SESSION_"
        private const val SESSION_PATH_CONTEXT_KEY = "_SHELL_PATH_"

        fun builder(): Builder {
            return Builder()
        }
    }

    init {
        this.workspaceRoot = builder.workspaceRoot
        this.useTemporaryWorkspace = builder.workspaceRoot == null
        this.startupCommands = builder.startupCommands.toList()
        this.shutdownCommands = builder.shutdownCommands.toList()
        this.commandTimeout = builder.commandTimeout
        this.startupTimeout = builder.startupTimeout
        this.terminationTimeout = builder.terminationTimeout
        this.maxOutputLines = builder.maxOutputLines
        this.maxOutputBytes = builder.maxOutputBytes
        this.shellCommand = builder.shellCommand.toList()
        this.environment = builder.environment.toMap()
        this.redactionRules = builder.redactionRules.toList()
    }

    /**
     * Initialize shell session.
     */
    fun initialize(config: Map<String, Any>) {
        try {
            var workspace = workspaceRoot
            if (useTemporaryWorkspace) {
                val tempDir = Files.createTempDirectory("shell_tool_")
                (config as MutableMap)[SESSION_PATH_CONTEXT_KEY] = tempDir
                workspace = tempDir
            } else {
                workspace?.let { Files.createDirectories(it) }
            }

            val session = ShellSession(workspace!!, shellCommand, environment)
            session.start()
            (config as MutableMap)[SESSION_INSTANCE_CONTEXT_KEY] = session

            log.info("Started shell session in workspace: {}", workspace)

            // Run startup commands
            for (command in startupCommands) {
                val result = session.execute(command, startupTimeout, maxOutputLines, maxOutputBytes)
                if (result.timedOut || (result.exitCode != null && result.exitCode != 0)) {
                    throw RuntimeException("Startup command failed: $command, exit code: ${result.exitCode}")
                }
            }
        } catch (e: Exception) {
            cleanup(config)
            throw RuntimeException("Failed to initialize shell session", e)
        }
    }

    /**
     * Clean up shell session.
     */
    fun cleanup(config: Map<String, Any>) {
        try {
            val session = config[SESSION_INSTANCE_CONTEXT_KEY] as ShellSession?
            if (session != null) {
                // Run shutdown commands
                for (command in shutdownCommands) {
                    try {
                        session.execute(command, commandTimeout, maxOutputLines, maxOutputBytes)
                    } catch (e: Exception) {
                        log.warn("Shutdown command failed: {}", command, e)
                    }
                }
            }
        } finally {
            doCleanup(config)
        }
    }

    private fun doCleanup(config: Map<String, Any>) {
        val session = config[SESSION_INSTANCE_CONTEXT_KEY] as ShellSession?
        if (session != null) {
            session.stop(terminationTimeout)
            (config as MutableMap).remove(SESSION_INSTANCE_CONTEXT_KEY)
        }

        val tempDir = config[SESSION_PATH_CONTEXT_KEY] as Path?
        if (tempDir != null) {
            try {
                deleteDirectory(tempDir)
            } catch (e: IOException) {
                log.warn("Failed to delete temporary directory: {}", tempDir, e)
            }
            (config as MutableMap).remove(SESSION_PATH_CONTEXT_KEY)
        }
    }

    /**
     * Execute a command in the current shell session.
     */
    fun executeCommand(command: String, config: Map<String, Any>): CommandResult {
        val session = config[SESSION_INSTANCE_CONTEXT_KEY] as ShellSession?
        if (session == null) {
            throw IllegalStateException("Shell session not initialized. Call initialize() first.")
        }

        log.info("Executing shell command: {}", command)
        val result = session.execute(command, commandTimeout, maxOutputLines, maxOutputBytes)

        // Apply redactions and track matches
        var output = result.output
        val allMatches = mutableMapOf<String, List<String>>()

        for (rule in redactionRules) {
            val redactionResult = rule.applyWithMatches(output)
            output = redactionResult.redactedContent
            if (redactionResult.matches.isNotEmpty()) {
                allMatches[rule.piiType] = redactionResult.matches
            }
        }

        return CommandResult(
            output,
            result.exitCode,
            result.timedOut,
            result.truncatedByLines,
            result.truncatedByBytes,
            result.totalLines,
            result.totalBytes,
            allMatches
        )
    }

    /**
     * Restart the shell session.
     */
    fun restartSession(config: Map<String, Any>) {
        val session = config[SESSION_INSTANCE_CONTEXT_KEY] as ShellSession?
        if (session == null) {
            throw IllegalStateException("Shell session not initialized.")
        }

        log.info("Restarting shell session")
        session.restart()

        // Re-run startup commands
        for (command in startupCommands) {
            session.execute(command, startupTimeout, maxOutputLines, maxOutputBytes)
        }
    }

    fun getMaxOutputLines(): Int {
        return maxOutputLines
    }

    fun getMaxOutputBytes(): Long? {
        return maxOutputBytes
    }

    private fun deleteDirectory(directory: Path) {
        if (Files.exists(directory)) {
            Files.walk(directory)
                .sorted(Comparator.reverseOrder())
                .forEach { path ->
                    try {
                        Files.delete(path)
                    } catch (e: IOException) {
                        log.warn("Failed to delete: {}", path, e)
                    }
                }
        }
    }

    /**
     * Persistent shell session that executes commands sequentially.
     */
    private inner class ShellSession(
        private val workspace: Path,
        private val command: List<String>,
        private val env: Map<String, String>
    ) {
        private val isWindows: Boolean
        private val isPowerShell: Boolean
        private var process: Process? = null
        private var stdin: BufferedWriter? = null
        private val outputQueue = LinkedBlockingQueue<OutputLine>()
        private var terminated = false

        init {
            // Detect shell type
            val shellCmd = if (command.isEmpty()) "" else command[0].lowercase()
            isPowerShell = shellCmd.contains("powershell")
            isWindows = shellCmd.contains("cmd") || isPowerShell
        }

        fun start() {
            val pb = ProcessBuilder(command)
            pb.directory(workspace.toFile())
            pb.environment().putAll(env)
            pb.redirectErrorStream(false) // Keep stderr separate for better error tracking

            process = pb.start()
            stdin = BufferedWriter(OutputStreamWriter(process!!.outputStream))

            // Start stdout reader thread
            Thread({ readerThread(process!!.inputStream, "stdout") }, "shell-stdout-reader").start()

            // Start stderr reader thread
            Thread({ readerThread(process!!.errorStream, "stderr") }, "shell-stderr-reader").start()
        }

        private fun readerThread(inputStream: InputStream, source: String) {
            try {
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        outputQueue.offer(OutputLine(source, line))
                    }
                }
            } catch (e: IOException) {
                log.debug("Stdout reader terminated", e)
            } finally {
                outputQueue.offer(OutputLine(source, null)) // EOF marker
            }
        }

        fun restart() {
            stop(terminationTimeout)
            try {
                start()
            } catch (e: IOException) {
                throw RuntimeException("Failed to restart shell session", e)
            }
        }

        fun stop(timeoutMs: Long) {
            val process = process ?: return
            if (!process.isAlive) return

            terminated = true
            try {
                stdin?.write("exit\n")
                stdin?.flush()
            } catch (e: IOException) {
                log.debug("Failed to send exit command", e)
            }

            try {
                if (!process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)) {
                    process.destroyForcibly()
                }
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
                process.destroyForcibly()
            }

            try {
                stdin?.close()
            } catch (e: IOException) {
                log.debug("Failed to close stdin", e)
            }
        }

        fun execute(command: String, timeoutMs: Long, maxOutputLines: Int, maxOutputBytes: Long?): CommandResult {
            val process = process ?: throw IllegalStateException("Shell session is not running")
            if (!process.isAlive) throw IllegalStateException("Shell session is not running")

            val marker = DONE_MARKER_PREFIX + UUID.randomUUID().toString().replace("-", "")
            val deadline = System.currentTimeMillis() + timeoutMs

            try {
                // Clear output queue
                outputQueue.clear()

                // Send command
                stdin?.write(command)
                if (!command.endsWith("\n")) {
                    stdin?.write("\n")
                }

                // Send marker command based on shell type
                if (isPowerShell) {
                    // PowerShell: use $LASTEXITCODE for exit code
                    stdin?.write(String.format("Write-Output \"%s \$LASTEXITCODE\"\n", marker))
                } else if (isWindows) {
                    // Windows cmd.exe: use ERRORLEVEL
                    stdin?.write(String.format("echo %s %%ERRORLEVEL%%\n", marker))
                } else {
                    // Unix/Linux: use $? for exit code
                    stdin?.write(String.format("printf '%s %%s\\n' \$?\n", marker))
                }
                stdin?.flush()

                // Collect output
                return collectOutput(marker, deadline, maxOutputLines, maxOutputBytes)

            } catch (e: IOException) {
                throw RuntimeException("Failed to execute command", e)
            }
        }

        private fun collectOutput(
            marker: String,
            deadline: Long,
            maxOutputLines: Int,
            maxOutputBytes: Long?
        ): CommandResult {
            val lines = mutableListOf<String>()
            var totalLines = 0
            var totalBytes: Long = 0
            var truncatedByLines = false
            var truncatedByBytes = false
            var exitCode: Int? = null
            var timedOut = false

            while (true) {
                val remaining = deadline - System.currentTimeMillis()
                if (remaining <= 0) {
                    timedOut = true
                    log.warn("Command timed out, restarting session")
                    restart()
                    break
                }

                try {
                    val outputLine = outputQueue.poll(remaining, TimeUnit.MILLISECONDS)
                    if (outputLine == null) {
                        timedOut = true
                        restart()
                        break
                    }

                    // Skip EOF markers
                    if (outputLine.content == null) {
                        continue
                    }

                    val line = outputLine.content

                    // Check for completion marker (only in stdout)
                    if ("stdout" == outputLine.source && line.startsWith(marker)) {
                        val parts = line.split(" ", limit = 2)
                        if (parts.size > 1) {
                            try {
                                exitCode = parts[1].trim().toInt()
                            } catch (e: NumberFormatException) {
                                // Ignore
                            }
                        }
                        break
                    }

                    totalLines++

                    // Format line with stderr label if needed
                    val formattedLine = if ("stderr" == outputLine.source) "[stderr] $line" else line

                    totalBytes += formattedLine.toByteArray().size + 1 // +1 for newline

                    if (totalLines <= maxOutputLines) {
                        if (maxOutputBytes == null || totalBytes <= maxOutputBytes) {
                            lines.add(formattedLine)
                        } else {
                            truncatedByBytes = true
                        }
                    } else {
                        truncatedByLines = true
                    }

                } catch (e: InterruptedException) {
                    Thread.currentThread().interrupt()
                    break
                }
            }

            val output = lines.joinToString("\n")
            return CommandResult(output, exitCode, timedOut, truncatedByLines, truncatedByBytes, totalLines, totalBytes)
        }
    }

    /**
     * Output line with source (stdout/stderr).
     */
    private data class OutputLine(val source: String, val content: String?)

    /**
     * Result of command execution.
     */
    data class CommandResult(
        val output: String,
        val exitCode: Int?,
        val timedOut: Boolean,
        val truncatedByLines: Boolean,
        val truncatedByBytes: Boolean,
        val totalLines: Int,
        val totalBytes: Long,
        val redactionMatches: Map<String, List<String>> = emptyMap()
    ) {
        fun isSuccess(): Boolean {
            return !timedOut && (exitCode == null || exitCode == 0)
        }
    }

    /**
     * Result of redaction operation with match information.
     */
    data class RedactionResult(val redactedContent: String, val matches: List<String>)

    /**
     * Redaction rule for sanitizing command output.
     */
    interface RedactionRule {
        /**
         * Apply redaction to content and return redacted content with matches.
         */
        fun applyWithMatches(content: String): RedactionResult

        /**
         * Get the PII type this rule detects.
         */
        val piiType: String
    }

    /**
     * Simple pattern-based redaction rule.
     */
    class PatternRedactionRule(
        private val pattern: Pattern,
        private val replacement: String,
        override val piiType: String
    ) : RedactionRule {
        constructor(pattern: String, replacement: String, piiType: String) : this(
            Pattern.compile(pattern),
            replacement,
            piiType
        )

        override fun applyWithMatches(content: String): RedactionResult {
            val matches = mutableListOf<String>()
            val matcher = pattern.matcher(content)

            while (matcher.find()) {
                matches.add(matcher.group())
            }

            val redacted = matcher.replaceAll(replacement)
            return RedactionResult(redacted, matches)
        }
    }

    /**
     * Builder for ShellSessionManager.
     */
    class Builder {
        var workspaceRoot: Path? = null
        val startupCommands = mutableListOf<String>()
        val shutdownCommands = mutableListOf<String>()
        var commandTimeout: Long = 30000 // 30 seconds
        var startupTimeout: Long = 10000 // 10 seconds
        var terminationTimeout: Long = 5000 // 5 seconds
        var maxOutputLines: Int = 1000
        var maxOutputBytes: Long? = null
        var shellCommand: List<String> = getDefaultShellCommand()
        val environment = mutableMapOf<String, String>()
        val redactionRules = mutableListOf<RedactionRule>()

        /**
         * Get default shell command based on the operating system.
         */
        private fun getDefaultShellCommand(): List<String> {
            val os = System.getProperty("os.name").lowercase()

            if (os.contains("windows")) {
                // Windows: use PowerShell for better compatibility and features
                return listOf("powershell.exe")
            } else if (os.contains("mac")) {
                // macOS: prefer zsh (default since Catalina), fallback to bash, then sh
                if (File("/bin/zsh").exists()) {
                    return listOf("/bin/zsh")
                } else if (File("/bin/bash").exists()) {
                    return listOf("/bin/bash")
                } else {
                    return listOf("/bin/sh")
                }
            } else {
                // Linux and other Unix-like systems: prefer bash, fallback to sh
                if (File("/bin/bash").exists()) {
                    return listOf("/bin/bash")
                } else {
                    return listOf("/bin/sh")
                }
            }
        }

        fun workspaceRoot(path: String): Builder {
            this.workspaceRoot = Path.of(path)
            return this
        }

        fun workspaceRoot(path: Path): Builder {
            this.workspaceRoot = path
            return this
        }

        fun addStartupCommand(command: String): Builder {
            this.startupCommands.add(command)
            return this
        }

        fun addShutdownCommand(command: String): Builder {
            this.shutdownCommands.add(command)
            return this
        }

        fun setStartupCommand(commands: List<String>): Builder {
            this.startupCommands.addAll(commands)
            return this
        }

        fun setShutdownCommand(commands: List<String>): Builder {
            this.shutdownCommands.addAll(commands)
            return this
        }

        fun commandTimeout(millis: Long): Builder {
            this.commandTimeout = millis
            return this
        }

        fun startupTimeout(millis: Long): Builder {
            this.startupTimeout = millis
            return this
        }

        fun terminationTimeout(millis: Long): Builder {
            this.terminationTimeout = millis
            return this
        }

        fun maxOutputLines(lines: Int): Builder {
            this.maxOutputLines = lines
            return this
        }

        fun maxOutputBytes(bytes: Long): Builder {
            this.maxOutputBytes = bytes
            return this
        }

        fun shellCommand(command: List<String>): Builder {
            this.shellCommand = command.toList()
            return this
        }

        fun environment(env: Map<String, String>): Builder {
            this.environment.putAll(env)
            return this
        }

        fun addRedactionRule(rule: RedactionRule): Builder {
            this.redactionRules.add(rule)
            return this
        }

        fun build(): ShellManager {
            return ShellManager(this)
        }
    }
}