package io.matrix.ide.plugin.tool

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.idl.parser.MdModelParser
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory
import java.nio.file.Files
import java.nio.file.Paths

@Serializable
data class CheckAvdlParams(
    @P("Path to the AVDL (Avro IDL) schema file (optional if avdlContent is provided)")
    val avdlPath: String? = null,
    @P("Direct AVDL content to validate (optional if avdlPath is provided)")
    val avdlContent: String? = null
) : ToolParams()

@Serializable
data class CheckResult(
    @P("Whether the AVDL syntax validation was successful")
    val success: Boolean,
    @P("Validation error messages if any")
    val errors: List<String> = emptyList(),
    @P("Error message if validation failed")
    val errorMessage: String? = null
) : ToolReturn()

class CheckAvdlTool : AbstractIntellijTool<CheckAvdlParams, CheckResult>("check_avdl") {
    private val log = LoggerFactory.getLogger(CheckAvdlTool::class.java)

    @Tool(
        name = "check_avdl",
        value = ["Validate AVDL (Avro IDL) file syntax. Parses the AVDL schema and checks for syntax errors."]
    )
    override fun execute(params: CheckAvdlParams): CheckResult {
        val parser = MdModelParser()

        val content = when {
            !params.avdlPath.isNullOrBlank() -> Files.readString(Paths.get(params.avdlPath))
            !params.avdlContent.isNullOrBlank() -> params.avdlContent
            else -> throw IllegalArgumentException("Either avdlPath or avdlContent must be provided")
        }

        val validateResult = parser.validate(content)

        if (validateResult.isValid) {
            return CheckResult(
                success = true,
                errors = emptyList()
            )
        } else {
            return CheckResult(
                success = false,
                errors = validateResult.errors,
                errorMessage = validateResult.message
            )
        }
    }
}