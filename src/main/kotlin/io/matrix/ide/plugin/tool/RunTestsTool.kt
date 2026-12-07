package io.matrix.ide.plugin.tool

import com.intellij.openapi.util.SystemInfo
import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

class RunTestsTool : AbstractIntellijTool<RunTestsParams, RunTestsResult>("run_tests") {
    private val log = LoggerFactory.getLogger(RunTestsTool::class.java)

    companion object {
        const val MAX_OUTPUT_LENGTH = 50_000
        const val TEST_EXECUTION_DEFAULT_TIMEOUT = 300 // 5 minutes

        fun truncate(text: String?): String {
            if (text != null && text.length > MAX_OUTPUT_LENGTH) {
                return text.substring(0, MAX_OUTPUT_LENGTH) + "\n... (output truncated)"
            }
            return text ?: ""
        }
    }

    @Tool(
        name = "run_tests",
        value = ["Run tests in the project. Supports custom test targets and working directories. Auto-detects build systems."]
    )
    override fun execute(params: RunTestsParams): RunTestsResult {
        try {
            val testTarget = params.testTarget
            val workingDir = params.workingDir

            val dir = determineWorkingDirectory(workingDir)
            val command = resolveTestCommand(dir.absolutePath, testTarget)

            if (command.isNullOrBlank()) {
                return RunTestsResult(
                    false,
                    "Error: Could not determine test command. No recognized build system found and no custom test command configured.",
                    emptyList(),
                    null
                )
            }

            val timeoutSeconds = getTimeout()
            log.info("Running tests: {} (timeout: {}s, dir: {})", command, timeoutSeconds, dir)

            val process = createProcess(command, dir)
            val output = readProcessOutput(process)
            val finished = process.waitFor(timeoutSeconds.toLong(), TimeUnit.SECONDS)

            if (!finished) {
                process.destroyForcibly()
                return formatTimeoutResult(output, timeoutSeconds)
            }

            val exitCode = process.exitValue()
            val result = parseTestResult(output, exitCode)

            return formatResult(result, output)
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            throw RuntimeException("Test execution was interrupted", e)
        } catch (e: Exception) {
            log.error("Error executing tests", e)
            return RunTestsResult(
                false,
                "Error: Failed to execute tests - ${e.message}",
                emptyList(),
                null
            )
        }
    }

    private fun determineWorkingDirectory(workingDir: String?): File {
        if (workingDir != null && workingDir.isNotBlank()) {
            return File(currentProject?.basePath, workingDir)
        }
        return File(currentProject?.basePath ?: throw IllegalStateException("Project base path is null"))
    }

    private fun resolveTestCommand(basePath: String, testTarget: String?): String? {
        // TODO: Implement custom command support and build system detection
        // For now, return a placeholder command
        return when {
            File(basePath, "pom.xml").exists() -> {
                if (testTarget.isNullOrBlank()) "mvn test"
                else "mvn test -Dtest=$testTarget"
            }

            File(basePath, "build.gradle").exists() || File(basePath, "build.gradle.kts").exists() -> {
                if (testTarget.isNullOrBlank()) "./gradlew test"
                else "./gradlew test --tests $testTarget"
            }

            File(basePath, "package.json").exists() -> {
                if (testTarget.isNullOrBlank()) "npm test"
                else "npm test $testTarget"
            }

            else -> null
        }
    }

    private fun createProcess(command: String, workingDir: File): Process {
        val processBuilder = if (SystemInfo.isWindows) {
            ProcessBuilder("cmd.exe", "/c", command)
        } else {
            ProcessBuilder("/bin/bash", "-c", command)
        }
        processBuilder.directory(workingDir)
        processBuilder.redirectErrorStream(true)
        return processBuilder.start()
    }

    private fun readProcessOutput(process: Process): String {
        val output = StringBuilder()
        BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                if (output.length < MAX_OUTPUT_LENGTH) {
                    output.append(line).append("\n")
                }
            }
        }
        return output.toString()
    }

    private fun getTimeout(): Int {
        // TODO: Implement timeout configuration
        return TEST_EXECUTION_DEFAULT_TIMEOUT
    }

    private fun formatTimeoutResult(output: String, timeoutSeconds: Int): RunTestsResult {
        return RunTestsResult(
            false,
            "Test execution timed out after $timeoutSeconds seconds.",
            emptyList(),
            truncate(output)
        )
    }

    private fun parseTestResult(output: String, exitCode: Int): TestResult {
        // TODO: Implement proper test result parsing
        return TestResult(
            if (exitCode == 0) TestResultStatus.PASSED else TestResultStatus.FAILED,
            exitCode,
            if (exitCode == 0) "All tests passed" else "Some tests failed",
            emptyList()
        )
    }

    private fun formatResult(result: TestResult, fullOutput: String): RunTestsResult {
        val message = result.summary
        val output = if (result.status != TestResultStatus.PASSED) {
            truncate(fullOutput)
        } else {
            null
        }

        return RunTestsResult(
            result.status == TestResultStatus.PASSED,
            message,
            result.failedTestNames,
            output
        )
    }
}

@Serializable
data class RunTestsParams(
    @P("Test target (e.g., fully qualified test class or method name)")
    val testTarget: String? = null,
    @P("Optional working directory (relative to project root)")
    val workingDir: String? = null
) : ToolParams()

enum class TestResultStatus {
    PASSED,
    FAILED,
    TIMEOUT
}

@Serializable
data class TestResult(
    val status: TestResultStatus,
    val exitCode: Int,
    val summary: String,
    val failedTestNames: List<String>
)

@Serializable
data class RunTestsResult(
    @P("Success status of the operation")
    val success: Boolean,
    @P("Message about the operation result")
    val message: String,
    @P("List of failed test names (if any)")
    val failedTests: List<String>,
    @P("Test output (truncated if too long)")
    val output: String?
) : ToolReturn()