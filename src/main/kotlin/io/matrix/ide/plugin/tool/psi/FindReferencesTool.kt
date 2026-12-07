package io.matrix.ide.plugin.tool.psi

import com.intellij.openapi.application.ReadAction
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.searches.ReferencesSearch
import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.ide.plugin.tool.AbstractIntellijTool
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import org.slf4j.LoggerFactory

data class FindReferencesParams(
    @P("File path relative to project root")
    val file: String? = null,
    @P("1-based line number where the symbol is defined")
    val line: Int? = null,
    @P("Optional symbol name to find references for")
    val symbol: String? = null
) : ToolParams()

data class ReferenceInfo(
    @P("Location of the reference (path:line)")
    val location: String
)

data class FindReferencesResult(
    @P("Success status of the operation")
    val success: Boolean,
    @P("Message about the operation result")
    val message: String,
    @P("Name of the symbol being referenced")
    val symbolName: String?,
    @P("List of references found")
    val references: List<ReferenceInfo>
) : ToolReturn()

class FindReferencesTool : AbstractIntellijTool<FindReferencesParams, FindReferencesResult>("find_references") {
    private val log = LoggerFactory.getLogger(FindReferencesTool::class.java)

    companion object {
        const val MAX_RESULTS = 50
    }

    @Tool(
        name = "find_references",
        value = ["Find all references (usages) of a symbol defined at a given file and line. Uses IntelliJ's semantic reference search, which is more accurate than text-based grep."]
    )
    override fun execute(params: FindReferencesParams): FindReferencesResult {
        try {
            val filePath = params.file
            val line = params.line ?: -1
            val symbol = params.symbol

            if (filePath.isNullOrBlank()) {
                return FindReferencesResult(
                    false,
                    "Error: 'file' parameter is required.",
                    null,
                    emptyList()
                )
            }
            if (line < 1) {
                return FindReferencesResult(
                    false,
                    "Error: 'line' parameter is required (1-based line number).",
                    null,
                    emptyList()
                )
            }

            val result = ReadAction.compute<FindReferencesResult, Throwable> {
                findReferences(filePath, line, symbol)
            }

            return result
        } catch (e: Exception) {
            log.error("Error finding references", e)
            return FindReferencesResult(
                false,
                "Error: Failed to find references - ${e.message}",
                null,
                emptyList()
            )
        }
    }

    private fun findReferences(filePath: String, line: Int, symbol: String?): FindReferencesResult {
        val projectBase = PsiToolUtil.getProjectBase(currentProject)
        if (projectBase == null) {
            return FindReferencesResult(
                false,
                "Error: Project base directory not found.",
                null,
                emptyList()
            )
        }

        val psiFile = PsiToolUtil.resolvePsiFile(currentProject, filePath)
        if (psiFile == null) {
            return FindReferencesResult(
                false,
                "Error: File not found or cannot be parsed: $filePath",
                null,
                emptyList()
            )
        }

        val target = PsiToolUtil.findNamedElementOnLine(psiFile, line, symbol)
        if (target == null) {
            return FindReferencesResult(
                false,
                "Error: No symbol definition found at $filePath:$line${if (symbol != null) " matching '$symbol'" else ""}. Ensure the line contains a symbol definition.",
                null,
                emptyList()
            )
        }

        val refs = ReferencesSearch.search(
            target, GlobalSearchScope.projectScope(currentProject)
        ).findAll()

        if (refs.isEmpty()) {
            return FindReferencesResult(
                true,
                "No references found for '${target.name}' defined at $filePath:$line",
                target.name,
                emptyList()
            )
        }

        val references = mutableListOf<ReferenceInfo>()
        for (ref in refs) {
            if (references.size >= MAX_RESULTS) break

            val refElement = ref.element
            val location = PsiToolUtil.formatLocation(refElement, projectBase)
            if (location != null) {
                references.add(ReferenceInfo(location))
            }
        }

        val message = "Found ${refs.size} reference(s) to '${target.name}'"

        return FindReferencesResult(
            true,
            message,
            target.name,
            references
        )
    }
}