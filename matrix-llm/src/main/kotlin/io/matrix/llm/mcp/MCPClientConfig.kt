package io.matrix.llm.mcp

import kotlinx.serialization.Serializable

@Serializable
data class MCPServerConfig(
    val name: String,
    val command: String,
    val args: List<String> = emptyList(),
    val env: Map<String, String> = emptyMap(),
    val workingDir: String? = null,
    val enabled: Boolean = true,
    val logEvents: Boolean = false,
    val autoStart: Boolean = true,
    val startDelayMs: Long = 3000,
    val healthCheckIntervalMs: Long = 5000,
    val maxRetries: Int = 3,
    val restartOnFailure: Boolean = true
)

@Serializable
data class MCPConfig(
    val servers: List<MCPServerConfig> = emptyList(),
    val defaultWorkingDir: String? = null,
    val globalEnv: Map<String, String> = emptyMap()
)