package io.matrix.ide.plugin.tool.psi

import com.intellij.openapi.application.ReadAction
import com.intellij.psi.PsiNameIdentifierOwner
import com.intellij.psi.search.searches.DefinitionsScopedSearch
import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.ide.plugin.tool.AbstractIntellijTool
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import org.slf4j.LoggerFactory

data class FindImplementationsParams(
    @P("File path relative to project root")
    val file: String? = null,
    @P("1-based line number where the symbol is defined")
    val line: Int? = null,
    @P("Optional symbol name to find implementations for")
    val symbol: String? = null
) : ToolParams()

data class ImplementationInfo(
    @P("Name of the implementation")
    val name: String,
    @P("Kind of the implementation (class, method, etc.)")
    val kind: String,
    @P("Location of the implementation (path:line)")
    val location: String
)

data class FindImplementationsResult(
    @P("Success status of the operation")
    val success: Boolean,
    @P("Message about the operation result")
    val message: String,
    @P("Name of the symbol being implemented")
    val symbolName: String?,
    @P("List of implementations found")
    val implementations: List<ImplementationInfo>
) : ToolReturn()

class FindImplementsTool : AbstractIntellijTool<FindImplementationsParams, FindImplementationsResult>("find_implements") {
    private val log = LoggerFactory.getLogger(FindImplementsTool::class.java)

    companion object {
        const val MAX_RESULTS = 50
    }

    @Tool(
        name = "find_implementations",
        value = ["Find implementations of an interface, abstract class, or abstract method. Uses IntelliJ's DefinitionsScopedSearch which works across languages (Java, Kotlin, etc.)."]
    )
    override fun execute(params: FindImplementationsParams): FindImplementationsResult {
        try {
            val filePath = params.file
            val line = params.line ?: -1
            val symbol = params.symbol

            if (filePath.isNullOrBlank()) {
                return FindImplementationsResult(
                    false,
                    "Error: 'file' parameter is required.",
                    null,
                    emptyList()
                )
            }
            if (line < 1) {
                return FindImplementationsResult(
                    false,
                    "Error: 'line' parameter is required (1-based line number).",
                    null,
                    emptyList()
                )
            }

            val result = ReadAction.compute<FindImplementationsResult, Throwable> {
                findImplementations(filePath, line, symbol)
            }

            return result
        } catch (e: Exception) {
            log.error("Error finding implementations", e)
            return FindImplementationsResult(
                false,
                "Error: Failed to find implementations - ${e.message}",
                null,
                emptyList()
            )
        }
    }

    private fun findImplementations(filePath: String, line: Int, symbol: String?): FindImplementationsResult {
        val projectBase = PsiToolUtil.getProjectBase(currentProject)
        if (projectBase == null) {
            return FindImplementationsResult(
                false,
                "Error: Project base directory not found.",
                null,
                emptyList()
            )
        }

        val psiFile = PsiToolUtil.resolvePsiFile(currentProject, filePath)
        if (psiFile == null) {
            return FindImplementationsResult(
                false,
                "Error: File not found or cannot be parsed: $filePath",
                null,
                emptyList()
            )
        }

        val target = PsiToolUtil.findNamedElementOnLine(psiFile, line, symbol)
        if (target == null) {
            return FindImplementationsResult(
                false,
                "Error: No symbol definition found at $filePath:$line${if (symbol != null) " matching '$symbol'" else ""}. Ensure the line contains a class, interface, or method definition.",
                null,
                emptyList()
            )
        }

        val implementations = mutableListOf<ImplementationInfo>()
        for (impl in DefinitionsScopedSearch.search(target).findAll()) {
            if (implementations.size >= MAX_RESULTS) break

            val location = PsiToolUtil.formatLocation(impl, projectBase)
            if (location == null) continue

            val name = (impl as? PsiNameIdentifierOwner)?.name ?: impl.text
            val kind = (impl as? PsiNameIdentifierOwner)?.let { PsiToolUtil.getElementKind(it) } ?: "symbol"

            implementations.add(ImplementationInfo(name, kind, location))
        }

        if (implementations.isEmpty()) {
            return FindImplementationsResult(
                true,
                "No implementations found for '${target.name}' defined at $filePath:$line",
                target.name,
                emptyList()
            )
        }

        val message = "Found ${implementations.size} implementation(s) of '${target.name}'"

        return FindImplementationsResult(
            true,
            message,
            target.name,
            implementations
        )
    }
}