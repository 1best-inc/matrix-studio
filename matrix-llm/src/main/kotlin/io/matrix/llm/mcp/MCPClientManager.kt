package io.matrix.llm.mcp

import dev.langchain4j.mcp.McpToolProvider
import dev.langchain4j.mcp.client.DefaultMcpClient
import dev.langchain4j.mcp.client.McpClient
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport
import io.matrix.llm.tools.file.FileManager
import org.slf4j.LoggerFactory
import java.lang.ProcessBuilder.Redirect
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class MCPClientManager {
    private val log = LoggerFactory.getLogger(MCPClientManager::class.java)
    private val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true; isLenient = true }

    private val clients = ConcurrentHashMap<String, McpClient>()
    private val toolProviders = ConcurrentHashMap<String, McpToolProvider>()
    private val processes = ConcurrentHashMap<String, Process>()
    private val configPath: Path
    private var globalEnv: Map<String, String> = emptyMap()

    constructor(configPath: String) : this(Path.of(configPath))

    constructor(configPath: Path) {
        this.configPath = configPath
        loadConfig()
    }

    fun loadConfig() {
        if (!Files.exists(configPath)) {
            log.warn("MCP config file not found: $configPath")
            return
        }

        try {
            val content = Files.readString(configPath)
            val config = json.decodeFromString<MCPConfig>(content)

            if (config.globalEnv.isNotEmpty()) {
                this.globalEnv = config.globalEnv
                log.info("Loaded ${globalEnv.size} global environment variables")
            }

            config.servers.filter { it.enabled }.forEach { server ->
                try {
                    val resolvedServer = resolveConfigEnv(server)

                    if (resolvedServer.autoStart) {
                        startServerProcess(resolvedServer)
                    }

                    if (resolvedServer.autoStart && resolvedServer.startDelayMs > 0) {
                        TimeUnit.MILLISECONDS.sleep(resolvedServer.startDelayMs)
                    }

                    createClient(resolvedServer)
                } catch (e: Exception) {
                    log.error("Failed to create MCP client for server '${server.name}'", e)
                }
            }

            log.info("Loaded ${clients.size} MCP clients from config")
        } catch (e: Exception) {
            log.error("Failed to load MCP config from $configPath", e)
        }
    }

    private fun startServerProcess(config: MCPServerConfig) {
        if (processes.containsKey(config.name)) {
            log.warn("Server '${config.name}' is already running")
            return
        }

        try {
            val commandList = mutableListOf(config.command)
            if (config.args.isNotEmpty()) {
                commandList.addAll(config.args)
            }

            val processBuilder = ProcessBuilder(commandList)

            config.workingDir?.let { processBuilder.directory(java.io.File(it)) }

            val processEnv = processBuilder.environment()
            globalEnv.forEach { (k, v) -> processEnv[k] = v }
            config.env.forEach { (k, v) -> processEnv[k] = v }

            processBuilder.redirectError(Redirect.INHERIT)
            processBuilder.redirectOutput(Redirect.INHERIT)

            val process = processBuilder.start()
            processes[config.name] = process

            log.info("Started local MCP server '${config.name}' with command: ${commandList.joinToString(" ")}")

            startHealthCheck(config)

        } catch (e: Exception) {
            log.error("Failed to start local MCP server '${config.name}'", e)
            throw e
        }
    }

    private fun startHealthCheck(config: MCPServerConfig) {
        if (config.healthCheckIntervalMs <= 0) {
            return
        }

        Thread {
            var retryCount = 0
            while (true) {
                try {
                    TimeUnit.MILLISECONDS.sleep(config.healthCheckIntervalMs)

                    val process = processes[config.name]
                    if (process == null || !process.isAlive) {
                        retryCount++
                        log.warn("MCP server '${config.name}' is not running (retry $retryCount/${config.maxRetries})")

                        if (config.restartOnFailure && retryCount <= config.maxRetries) {
                            log.info("Restarting MCP server '${config.name}'")
                            startServerProcess(config)
                            retryCount = 0
                        } else if (retryCount > config.maxRetries) {
                            log.error("MCP server '${config.name}' failed after ${config.maxRetries} retries")
                            break
                        }
                    } else {
                        retryCount = 0
                    }
                } catch (e: InterruptedException) {
                    Thread.currentThread().interrupt()
                    break
                } catch (e: Exception) {
                    log.error("Health check error for server '${config.name}'", e)
                }
            }
        }.start()
    }

    fun stopServer(serverName: String): Boolean {
        val process = processes.remove(serverName) ?: return false

        try {
            process.destroyForcibly()
            process.waitFor(5, TimeUnit.SECONDS)
            log.info("Stopped MCP server process: $serverName")
            closeClient(serverName)
            return true
        } catch (e: Exception) {
            log.error("Failed to stop MCP server '${serverName}'", e)
            return false
        }
    }

    fun stopAllServers() {
        processes.keys.toList().forEach { stopServer(it) }
    }

    fun isServerRunning(serverName: String): Boolean {
        return processes[serverName]?.isAlive ?: false
    }

    fun getRunningServers(): List<String> {
        return processes.filterValues { it.isAlive }.keys.toList()
    }

    fun startServer(config: MCPServerConfig): Boolean {
        if (processes.containsKey(config.name)) {
            log.warn("Server '${config.name}' is already running")
            return true
        }

        val resolvedServer = resolveConfigEnv(config)

        return try {
            startServerProcess(resolvedServer)

            if (resolvedServer.startDelayMs > 0) {
                TimeUnit.MILLISECONDS.sleep(resolvedServer.startDelayMs)
            }

            if (!clients.containsKey(resolvedServer.name)) {
                createClient(resolvedServer)
            }

            true
        } catch (e: Exception) {
            log.error("Failed to start server '${resolvedServer.name}'", e)
            false
        }
    }

    fun createClient(config: MCPServerConfig): McpClient {
        val transport = createStdioTransport(config)

        val client = DefaultMcpClient.builder()
            .key(config.name)
            .transport(transport)
            .build()

        clients[config.name] = client

        val toolProvider = McpToolProvider.builder()
            .mcpClients(client)
            .build()

        toolProviders[config.name] = toolProvider

        log.info("Created MCP client for server '${config.name}'")
        return client
    }

    private fun createStdioTransport(config: MCPServerConfig): StdioMcpTransport {
        val commandList = mutableListOf(config.command)
        if (config.args.isNotEmpty()) {
            commandList.addAll(config.args)
        }

        return try {
            StdioMcpTransport.builder()
                .command(commandList)
                .logEvents(true)
                .environment(config.env)
                .build()
        } catch (e: Exception) {
            log.error("Failed to create STDIO transport for server '${config.name}'", e)
            throw e
        }
    }

    fun getClient(name: String): McpClient? = clients[name]

    fun getToolProvider(name: String): McpToolProvider? = toolProviders[name]

    fun getAllToolProviders(): List<McpToolProvider> = toolProviders.values.toList()

    fun getRunningClients(): List<String> = clients.keys.toList()

    fun closeClient(name: String) {
        clients[name]?.close()
        clients.remove(name)
        toolProviders.remove(name)
        log.info("Closed MCP client: $name")
    }

    fun closeAll() {
        clients.forEach { (name, client) ->
            try {
                client.close()
            } catch (e: Exception) {
                log.warn("Failed to close MCP client '$name'", e)
            }
        }
        clients.clear()
        toolProviders.clear()
        log.info("Closed all MCP clients")
    }

    fun listTools(serverName: String): List<String> {
        val client = clients[serverName] ?: return emptyList()
        return try {
            client.listTools().map { it.name() }
        } catch (e: Exception) {
            log.warn("Failed to list tools for server '$serverName'", e)
            emptyList()
        }
    }

    fun listAllTools(): Map<String, List<String>> {
        return clients.keys.associateWith { listTools(it) }
    }

    private fun resolveEnvVar(value: String): String {
        val pattern = Regex("\\$\\{([^}]+)}")
        return pattern.replace(value) { match ->
            val envVarName = match.groupValues[1]
            if (envVarName == "PROJECT_DIR") {
                FileManager.workDir.ifEmpty { match.value }
            } else {
                System.getenv(envVarName) ?: match.value
            }
        }
    }

    private fun resolveConfigEnv(config: MCPServerConfig): MCPServerConfig {
        return config.copy(
            command = resolveEnvVar(config.command),
            args = config.args.map { resolveEnvVar(it) },
            workingDir = config.workingDir?.let { resolveEnvVar(it) },
            env = config.env.mapValues { (_, v) -> resolveEnvVar(v) }
        )
    }

    fun getCodeGraphToolProvider(): McpToolProvider? {
        return getToolProvider("codegraph")
    }

    fun isCodeGraphAvailable(): Boolean {
        return isServerRunning("codegraph") || getClient("codegraph") != null
    }

    companion object {
        private var instance: MCPClientManager? = null

        fun getInstance(): MCPClientManager {
            return instance ?: throw IllegalStateException("MCPClientManager not initialized")
        }

        fun initialize(configPath: String): MCPClientManager {
            if (instance == null) {
                instance = MCPClientManager(configPath)
            }
            return instance!!
        }

        fun initialize(configPath: Path): MCPClientManager {
            if (instance == null) {
                instance = MCPClientManager(configPath)
            }
            return instance!!
        }
    }
}