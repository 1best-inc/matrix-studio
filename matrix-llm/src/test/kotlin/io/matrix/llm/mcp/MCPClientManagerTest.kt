package io.matrix.llm.mcp

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertEquals

class MCPClientManagerTest {
    
    @TempDir
    lateinit var tempDir: Path
    
    private lateinit var configPath: Path
    
    @BeforeEach
    fun setup() {
        configPath = tempDir.resolve("mcp-config.json")
    }
    
    @AfterEach
    fun cleanup() {
        try {
            MCPClientManager.getInstance().closeAll()
            MCPClientManager.getInstance().stopAllServers()
        } catch (e: Exception) {
            // Ignore if not initialized
        }
    }
    
    @Test
    fun `test load empty config`() {
        val configContent = """
        {
          "servers": []
        }
        """.trimIndent()
        
        java.nio.file.Files.writeString(configPath, configContent)
        
        val manager = MCPClientManager.initialize(configPath)
        assertNotNull(manager)
        assertTrue(manager.getRunningClients().isEmpty())
    }
    
    @Test
    fun `test load config with codegraph`() {
        val configContent = """
        {
          "defaultWorkingDir": "/tmp",
          "globalEnv": {},
          "servers": [
            {
              "name": "codegraph",
              "command": "codegraph",
              "args": ["serve", "--mcp"],
              "workingDir": "/tmp",
              "enabled": false,
              "autoStart": true,
              "startDelayMs": 3000,
              "healthCheckIntervalMs": 5000,
              "maxRetries": 3,
              "restartOnFailure": true
            }
          ]
        }
        """.trimIndent()
        
        java.nio.file.Files.writeString(configPath, configContent)
        
        val manager = MCPClientManager.initialize(configPath)
        assertNotNull(manager)
        assertTrue(manager.getRunningServers().isEmpty())
    }
    
    @Test
    fun `test server config`() {
        val config = MCPServerConfig(
            name = "codegraph",
            command = "codegraph",
            args = listOf("serve", "--mcp"),
            workingDir = "/tmp",
            enabled = true,
            autoStart = true,
            startDelayMs = 3000,
            healthCheckIntervalMs = 5000,
            maxRetries = 3,
            restartOnFailure = true
        )
        
        assertEquals("codegraph", config.name)
        assertEquals("codegraph", config.command)
        assertEquals(listOf("serve", "--mcp"), config.args)
        assertEquals("/tmp", config.workingDir)
        assertTrue(config.enabled)
        assertTrue(config.autoStart)
        assertEquals(3000, config.startDelayMs)
        assertEquals(5000, config.healthCheckIntervalMs)
        assertEquals(3, config.maxRetries)
        assertTrue(config.restartOnFailure)
    }
}