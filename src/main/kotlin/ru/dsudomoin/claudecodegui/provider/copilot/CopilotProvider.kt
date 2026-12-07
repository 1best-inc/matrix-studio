package ru.dsudomoin.claudecodegui.provider.copilot

import com.intellij.openapi.diagnostic.Logger
import com.intellij.util.io.awaitExit
import io.matrix.llm.models.Message
import io.matrix.llm.models.Role
import io.matrix.llm.models.StreamEvent
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.serialization.json.*
import ru.dsudomoin.claudecodegui.bridge.BridgeManager
import ru.dsudomoin.claudecodegui.bridge.NodeDetector
import ru.dsudomoin.claudecodegui.bridge.ParsedEvent
import ru.dsudomoin.claudecodegui.bridge.ProcessEnvironment.withNodeEnvironment
import ru.dsudomoin.claudecodegui.bridge.SDKMessageParser
import ru.dsudomoin.claudecodegui.provider.AiProvider
import ru.dsudomoin.claudecodegui.service.SettingsService
import java.io.BufferedWriter
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Copilot Provider that delegates to the Node.js bridge running @github/copilot-sdk.
 *
 * The Node.js SDK automatically bundles the Copilot CLI, so no separate CLI installation is required.
 * Supports BYOK (Bring Your Own Key) mode for OpenAI, Anthropic, Azure, Ollama, and other providers.
 *
 * Communication is bidirectional (same protocol as ClaudeProvider):
 *   - stdin line 1: JSON command
 *   - stdin subsequent lines: permission responses
 *   - stdout: tagged lines [TAG]payload
 */
class CopilotProvider : AiProvider {
    override val id = "copilot"
    override val displayName = "Copilot"

    private val log = Logger.getInstance(CopilotProvider::class.java)

    @Volatile
    private var currentProcess: Process? = null

    @Volatile
    private var stdinWriter: BufferedWriter? = null

    override var sessionId: String? = null
        private set

    /** Set sessionId for resuming a session from history. */
    override fun setResumeSessionId(id: String) {
        sessionId = id
    }

    var projectDir: String? = null

    override fun isConfigured(): Boolean {
        return NodeDetector.detect() != null
    }

    /** Send a permission response back to the bridge process via stdin. */
    override fun sendPermissionResponse(callId: String, allow: Boolean, message: String?) {
        try {
            val response = buildJsonObject {
                put("allow", allow)
                if (!allow && message != null) put("message", message)
            }
            stdinWriter?.let { writer ->
                writer.write(response.toString())
                writer.newLine()
                writer.flush()
            }
        } catch (e: Exception) {
            log.warn("Failed to send permission response: ${e.message}")
        }
    }

    /** Send an elicitation response back to the bridge process via stdin. */
    override fun sendElicitationResponse(callId: String, allow: Boolean, value: JsonElement?) {
        try {
            val response = buildJsonObject {
                put("allow", allow)
                if (allow && value != null) put("value", value)
                if (!allow) put("message", "User cancelled elicitation")
            }
            stdinWriter?.let { writer ->
                writer.write(response.toString())
                writer.newLine()
                writer.flush()
            }
        } catch (e: Exception) {
            log.warn("Failed to send elicitation response: ${e.message}")
        }
    }

    /** Send a permission response with updatedInput (for AskUserQuestion). */
    override fun sendPermissionResponseWithInput(callId: String, allow: Boolean, updatedInput: JsonElement) {
        try {
            val response = buildJsonObject {
                put("allow", allow)
                put("updatedInput", updatedInput)
            }
            stdinWriter?.let { writer ->
                writer.write(response.toString())
                writer.newLine()
                writer.flush()
            }
        } catch (e: Exception) {
            log.warn("Failed to send permission response with input: ${e.message}")
        }
    }

    override fun sendMessage(
        messages: List<Message>,
        model: String,
        maxTokens: Int,
        systemPrompt: String?,
        permissionMode: String,
        streaming: Boolean
    ): Flow<StreamEvent> = channelFlow {
        // Ensure bridge is ready (extract + npm install)
        if (!BridgeManager.isReady) {
            send(StreamEvent.TextDelta("Setting up Copilot SDK bridge (first run)...\n"))
            val ready = withContext(Dispatchers.IO) { BridgeManager.ensureReady() }
            if (!ready) {
                send(StreamEvent.Error("Failed to set up SDK bridge. Check that Node.js 18+ is installed."))
                return@channelFlow
            }
        } else {
            // Always re-extract scripts to pick up plugin updates
            withContext(Dispatchers.IO) { BridgeManager.ensureScriptsUpdated() }
        }

        val nodePath = NodeDetector.detect()
        if (nodePath == null) {
            send(StreamEvent.Error("Node.js not found. Install Node.js 18+ and restart IDE."))
            return@channelFlow
        }

        // Build the stdin payload
        val lastUserMessage = messages.lastOrNull { it.role == Role.USER }
        if (lastUserMessage == null) {
            send(StreamEvent.Error("No user message to send."))
            return@channelFlow
        }

        val cwd = projectDir ?: System.getProperty("user.dir")
        val settingsService = SettingsService.getInstance()
        val settings = settingsService.state

        val aiModel = settingsService.getAiModel(model.ifBlank { settings.claudeModel })

        log.info("CopilotProvider: sendMessage - model=$model, aiModel=$aiModel")

        val payload = buildJsonObject {
            put("command", "send")
            put("message", lastUserMessage.textContent)
            put("cwd", cwd)
            put("permissionMode", permissionMode.ifBlank { "default" })
            // Model configuration from unified model settings, fallback to copilot defaults
            if (aiModel != null) {
                if (aiModel.model.isNotBlank()) put("model", aiModel.model)
                if (aiModel.apiKey.isNotBlank()) put("byokToken", aiModel.apiKey)
                if (aiModel.baseUrl.isNotBlank()) put("byokBaseUrl", aiModel.baseUrl)
            } else {
                // Fallback to copilot-specific settings
                if (settings.copilotModel.isNotBlank()) put("model", settings.copilotModel)
                if (settings.copilotByokToken.isNotBlank()) put("byokToken", settings.copilotByokToken)
                if (settings.copilotByokBaseUrl.isNotBlank()) put("byokBaseUrl", settings.copilotByokBaseUrl)
            }
            // Provider type: use aiModel's baseUrl to determine, or fallback to settings
            val byokProvider = when {
                aiModel?.baseUrl?.contains("anthropic") == true -> "anthropic"
                aiModel?.baseUrl?.contains("azure") == true -> "azure"
                aiModel?.baseUrl?.isNotBlank() == true -> "openai"
                else -> settings.copilotByokProvider
            }
            put("byokProvider", byokProvider)
            if (systemPrompt?.isNotBlank() == true) put("systemPrompt", systemPrompt)
            put("streaming", streaming)
            sessionId?.let { put("sessionId", it) }
            // Additional options
            if (settings.allowedTools.isNotBlank()) put("allowedTools", settings.allowedTools)
            if (settings.disallowedTools.isNotBlank()) put("disallowedTools", settings.disallowedTools)
        }

        send(StreamEvent.SkillStart)

        try {
            withContext(Dispatchers.IO) {
                val copilotBridgeScript = File(BridgeManager.bridgeDir, "copilot-bridge.mjs")
                if (!copilotBridgeScript.exists()) {
                    send(StreamEvent.Error("Copilot bridge script not found. Please restart IDE."))
                    return@withContext
                }

                val process = ProcessBuilder(
                    nodePath,
                    copilotBridgeScript.absolutePath
                )
                    .directory(BridgeManager.bridgeDir)
                    .withNodeEnvironment(nodePath)
                    .redirectErrorStream(false)
                    .start()

                currentProcess = process

                // Write JSON payload as first line, keep stdin open for permission responses
                val writer = process.outputStream.bufferedWriter()
                stdinWriter = writer
                writer.write(payload.toString())
                writer.newLine()
                writer.flush()

                val stderrLines = java.util.concurrent.CopyOnWriteArrayList<String>()
                var receivedError = false

                coroutineScope {
                    val stderrReaderJob = launch(Dispatchers.IO) {
                        try {
                            process.errorStream.bufferedReader().use { stderrReader ->
                                var stderrLine: String?
                                while (stderrReader.readLine().also { stderrLine = it } != null) {
                                    stderrLine?.let {
                                        log.info("Copilot Bridge: $it")
                                        stderrLines.add(it)
                                    }
                                }
                            }
                        } catch (_: Exception) {
                            // Process may exit abruptly/cancel; safe to ignore.
                        }
                    }

                    try {
                        process.inputStream.bufferedReader().use { reader ->
                            var line: String?
                            while (reader.readLine().also { line = it } != null) {
                                if (!currentCoroutineContext().isActive) {
                                    process.destroyForcibly()
                                    break
                                }

                                val parsed = SDKMessageParser.parse(line!!) ?: continue

                                when (parsed) {
                                    is ParsedEvent.SessionId -> {
                                        sessionId = parsed.id
                                        log.info("Copilot session: ${parsed.id}")
                                    }

                                    is ParsedEvent.Stream -> {
                                        if (parsed.event is StreamEvent.Error) receivedError = true
                                        send(parsed.event)
                                    }
                                }
                            }
                        }
                    } finally {
                        runCatching { writer.close() }
                        stdinWriter = null
                        runCatching { process.inputStream.close() }
                        runCatching { process.errorStream.close() }
                        stderrReaderJob.cancel()
                        withTimeoutOrNull(1000) { stderrReaderJob.join() }
                    }
                }

                val exitCode = process.awaitExit()
                if (exitCode != 0) {
                    log.warn("Copilot Bridge exited with code $exitCode")
                    if (!receivedError && stderrLines.isNotEmpty()) {
                        val stderrText = stderrLines.takeLast(10).joinToString("\n")
                        send(StreamEvent.Error("Copilot Bridge exited with code $exitCode:\n$stderrText"))
                    }
                }

                currentProcess = null
            }
        } catch (e: CancellationException) {
            abort()
            throw e
        } catch (e: Exception) {
            abort()
            send(StreamEvent.Error("Copilot Bridge error: ${e.message}"))
        }

        send(StreamEvent.SkillEnd())
    }

    /**
     * Fetch slash commands from the SDK bridge.
     * Spawns a short-lived bridge process with command=getSlashCommands.
     */
    override suspend fun fetchSlashCommands(): List<Pair<String, String>> = withContext(Dispatchers.IO) {
        val cwd = projectDir ?: System.getProperty("user.dir")
        val localCommands = discoverLocalSlashCommands(cwd)

        try {
            if (!BridgeManager.isReady) {
                val ready = BridgeManager.ensureReady()
                if (!ready) {
                    log.warn("Bridge not ready for slash commands; using local only")
                    return@withContext localCommands
                }
            } else {
                BridgeManager.ensureScriptsUpdated()
            }

            val nodePath = NodeDetector.detect()
            if (nodePath == null) {
                return@withContext localCommands
            }

            val copilotBridgeScript = File(BridgeManager.bridgeDir, "copilot-bridge.mjs")
            if (!copilotBridgeScript.exists()) {
                return@withContext localCommands
            }

            val payload = buildJsonObject {
                put("command", "getSlashCommands")
                put("cwd", cwd)
            }

            val process = ProcessBuilder(nodePath, copilotBridgeScript.absolutePath)
                .directory(BridgeManager.bridgeDir)
                .withNodeEnvironment(nodePath)
                .redirectErrorStream(true)
                .start()

            process.outputStream.bufferedWriter().use { writer ->
                writer.write(payload.toString())
                writer.newLine()
                writer.flush()
            }

            val result = mutableListOf<Pair<String, String>>()

            process.inputStream.bufferedReader().use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val l = line ?: continue
                    if (!l.startsWith("[SLASH_COMMANDS]")) {
                        if (l.isNotBlank()) log.debug("Copilot Bridge: $l")
                        continue
                    }
                    val json = l.removePrefix("[SLASH_COMMANDS]")
                    try {
                        val arr = Json.parseToJsonElement(json).jsonArray
                        for (elem in arr) {
                            val pair = when {
                                elem is JsonObject -> {
                                    val name = elem["name"]?.jsonPrimitive?.contentOrNull
                                    val desc = elem["description"]?.jsonPrimitive?.contentOrNull ?: ""
                                    if (name.isNullOrBlank()) null else name to desc
                                }
                                elem is JsonPrimitive -> {
                                    val name = elem.contentOrNull
                                    if (name.isNullOrBlank()) null else name to ""
                                }
                                else -> null
                            }
                            if (pair != null) result.add(pair)
                        }
                    } catch (e: Exception) {
                        log.warn("Failed to parse slash commands: ${e.message}")
                    }
                }
            }

            val exited = process.waitFor(20, TimeUnit.SECONDS)
            if (!exited) {
                process.destroyForcibly()
            }

            val merged = mergeSlashCommands(result, localCommands)
            log.info("Slash commands: sdk=${result.size}, local=${localCommands.size}, merged=${merged.size}")
            merged
        } catch (e: Exception) {
            log.warn("Failed to fetch slash commands: ${e.message}")
            localCommands
        }
    }

    private fun mergeSlashCommands(
        sdkCommands: List<Pair<String, String>>,
        localCommands: List<Pair<String, String>>,
    ): List<Pair<String, String>> {
        val byName = LinkedHashMap<String, Pair<String, String>>()

        fun putAll(commands: List<Pair<String, String>>) {
            for ((rawName, rawDesc) in commands) {
                val normalizedName = normalizeSlashName(rawName) ?: continue
                val key = normalizedName.lowercase()
                val desc = rawDesc.trim()
                val existing = byName[key]
                if (existing == null) {
                    byName[key] = normalizedName to desc
                } else if (existing.second.isBlank() && desc.isNotBlank()) {
                    byName[key] = existing.first to desc
                }
            }
        }

        putAll(sdkCommands)
        putAll(localCommands)
        return byName.values.toList()
    }

    private fun normalizeSlashName(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        return if (trimmed.startsWith("/")) trimmed else "/$trimmed"
    }

    private fun discoverLocalSlashCommands(cwd: String): List<Pair<String, String>> {
        val home = System.getProperty("user.home")
        val candidates = linkedSetOf<File>()
        if (!home.isNullOrBlank()) {
            candidates += File(home, ".claude/skills")
            candidates += File(home, ".claude/commands")
        }
        candidates += File(cwd, ".claude/skills")
        candidates += File(cwd, ".claude/commands")

        val found = LinkedHashMap<String, Pair<String, String>>()

        fun put(name: String, description: String) {
            val normalized = normalizeSlashName(name) ?: return
            val key = normalized.lowercase()
            val desc = description.trim()
            val existing = found[key]
            if (existing == null || (existing.second.isBlank() && desc.isNotBlank())) {
                found[key] = normalized to desc
            }
        }

        for (root in candidates) {
            if (!root.exists() || !root.isDirectory) continue

            if (root.name == "skills") {
                root.walkTopDown()
                    .onEnter { file -> file == root || file.name != ".git" }
                    .forEach { file ->
                        if (!file.isFile || !file.name.equals("SKILL.md", ignoreCase = true)) return@forEach
                        val skillDir = file.parentFile ?: return@forEach
                        val skillName = skillDir.name.trim()
                        if (skillName.isBlank() || skillName.startsWith(".")) return@forEach
                        val desc = readMarkdownSummary(file) ?: "Local skill"
                        put("/$skillName", desc)
                    }
            } else if (root.name == "commands") {
                root.walkTopDown()
                    .onEnter { file -> file == root || file.name != ".git" }
                    .forEach { file ->
                        if (!file.isFile) return@forEach
                        val ext = file.extension.lowercase()
                        if (ext != "md" && ext != "markdown") return@forEach
                        val cmdName = file.nameWithoutExtension.trim()
                        if (cmdName.isBlank()) return@forEach
                        val desc = readMarkdownSummary(file) ?: "Local command"
                        put("/$cmdName", desc)
                    }
            }
        }

        return found.values.toList()
    }

    private fun readMarkdownSummary(file: File): String? {
        return runCatching {
            file.useLines { lines ->
                lines.map { it.trim() }
                    .firstOrNull { line ->
                        line.isNotBlank() &&
                            line != "---" &&
                            !line.startsWith("#") &&
                            !line.startsWith("```")
                    }
            }
        }.getOrNull()
    }

    override fun abort() {
        val writer = stdinWriter
        val process = currentProcess
        stdinWriter = null
        currentProcess = null

        if (writer != null && process != null && process.isAlive) {
            try {
                val abortCmd = buildJsonObject { put("command", "abort") }
                writer.write(abortCmd.toString())
                writer.newLine()
                writer.flush()
                log.info("Sent abort command to Copilot bridge")
            } catch (e: Exception) {
                log.warn("Failed to send abort command: ${e.message}")
            }

            runCatching { writer.close() }
            try {
                val exited = process.waitFor(1500, TimeUnit.MILLISECONDS)
                if (!exited && process.isAlive) {
                    process.destroy()
                }
                val exitedAfterDestroy = !process.isAlive || process.waitFor(1000, TimeUnit.MILLISECONDS)
                if (!exitedAfterDestroy && process.isAlive) {
                    log.warn("Copilot bridge did not exit after abort, force killing")
                    process.destroyForcibly()
                }
            } catch (_: Exception) {
                process.destroyForcibly()
            }
            runCatching { process.inputStream.close() }
            runCatching { process.errorStream.close() }
            runCatching { process.outputStream.close() }
            return
        }

        runCatching { writer?.close() }
        process?.let {
            runCatching { it.destroyForcibly() }
            runCatching { it.inputStream.close() }
            runCatching { it.errorStream.close() }
            runCatching { it.outputStream.close() }
        }
    }

    override fun stopTask(taskId: String): Boolean {
        return sendBridgeCommand(buildJsonObject {
            put("command", "stopTask")
            put("taskId", taskId)
        })
    }

    override fun rewindFiles(userMessageId: String): Boolean {
        return sendBridgeCommand(buildJsonObject {
            put("command", "rewindFiles")
            put("userMessageId", userMessageId)
        })
    }

    override fun setModel(model: String): Boolean {
        return sendBridgeCommand(buildJsonObject {
            put("command", "setModel")
            put("model", model)
        })
    }

    override fun setPermissionMode(mode: String): Boolean {
        return sendBridgeCommand(buildJsonObject {
            put("command", "setPermissionMode")
            put("mode", mode)
        })
    }

    private fun sendBridgeCommand(command: JsonObject): Boolean {
        val writer = stdinWriter
        val process = currentProcess
        if (writer != null && process != null && process.isAlive) {
            try {
                writer.write(command.toString())
                writer.newLine()
                writer.flush()
                log.info("Sent Copilot bridge command: ${command["command"]}")
                return true
            } catch (e: Exception) {
                log.warn("Failed to send Copilot bridge command: ${e.message}")
                return false
            }
        }
        return false
    }

    override fun close() {
        abort()
    }

    override fun resetSession() {
        sessionId = null
    }
}
