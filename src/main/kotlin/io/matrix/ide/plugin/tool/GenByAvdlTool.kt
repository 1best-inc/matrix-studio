package io.matrix.ide.plugin.tool

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.codegen.GenerateContext
import io.matrix.ide.plugin.domain.codegen.CodeGenerateService
import io.matrix.idl.parser.MdModelParser
import io.matrix.idl.parser.MdParseListener
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory

@Serializable
data class GenByAvdlParams(
    @P("Path to the AVDL (Avro IDL) schema file")
    val avdlPath: String,
    @P("Base package name for the generated code")
    val basePackage: String,
    @P("Optional working directory relative to project root (default: project root)")
    val workingDir: String? = null
) : ToolParams()

@Serializable
data class GenByAvdlResult(
    @P("Whether the code generation was successful")
    val success: Boolean,
    @P("Number of code files generated")
    val generatedCount: Int = 0,
    @P("Error message if generation failed")
    val errorMessage: String? = null
) : ToolReturn()

class GenByAvdlTool : AbstractIntellijTool<GenByAvdlParams, GenByAvdlResult>("gen_by_avdl") {
    private val log = LoggerFactory.getLogger(GenByAvdlTool::class.java)

    @Tool(
        name = "gen_by_avdl",
        value = ["Generate code from AVDL (Avro IDL) file. Parses the AVDL schema and generates corresponding code files based on the blueprint definition."]
    )
    override fun execute(params: GenByAvdlParams): GenByAvdlResult {
        try {
            val codeGenService = currentProject.getService(CodeGenerateService::class.java)
            val parser = MdModelParser()
            val listener = MdParseListener.of()
            val blueprint = parser.parseFile(params.avdlPath, listener)
            val mdFiles = blueprint.getAllFiles()
            val hintMap = mutableMapOf<String, Any>(
                GenerateContext.HINT_BASE_PACKAGE to params.basePackage
            )
            val context = codeGenService.generate(mdFiles, hintMap)
            return GenByAvdlResult(
                success = true,
                generatedCount = context.generatedCount
            )
        } catch (ex: Exception) {
            log.error("Error generating code from AVDL: {}", ex.message, ex)
            return GenByAvdlResult(
                success = false,
                errorMessage = ex.message
            )
        }
    }
}