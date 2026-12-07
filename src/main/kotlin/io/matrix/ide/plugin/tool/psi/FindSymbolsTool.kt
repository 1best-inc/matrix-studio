package io.matrix.ide.plugin.tool.psi

import com.intellij.openapi.application.ReadAction
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiNameIdentifierOwner
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.PsiSearchHelper
import com.intellij.psi.search.UsageSearchContext
import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.ide.plugin.tool.AbstractIntellijTool
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import org.slf4j.LoggerFactory

data class FindSymbolsParams(
    @P("Name of the symbol to search for")
    val name: String? = null,
    @P("Optional kind of symbol to filter by (class, method, field, etc.)")
    val kind: String? = null
) : ToolParams()

data class SymbolInfo(
    @P("Symbol name")
    val name: String,
    @P("Symbol kind (class, method, field, etc.)")
    val kind: String,
    @P("Location of the symbol (path:line)")
    val location: String? = null
)

data class FindSymbolsResult(
    @P("Success status of the operation")
    val success: Boolean,
    @P("Message about the operation result")
    val message: String,
    @P("List of symbols found")
    val symbols: List<SymbolInfo>
) : ToolReturn()

class FindSymbolsTool : AbstractIntellijTool<FindSymbolsParams, FindSymbolsResult>("find_symbols") {
    private val log = LoggerFactory.getLogger(FindSymbolsTool::class.java)

    companion object {
        const val MAX_RESULTS = 50
    }

    @Tool(
        name = "find_symbols",
        value = ["Search for symbol definitions (classes, methods, fields) by name across the project. Unlike text search, this only returns actual declarations, not usages."]
    )
    override fun execute(params: FindSymbolsParams): FindSymbolsResult {
        try {
            val name = params.name
            val kind = params.kind

            if (name.isNullOrBlank()) {
                return FindSymbolsResult(
                    false,
                    "Error: 'name' parameter is required.",
                    emptyList()
                )
            }

            val result = ReadAction.compute<FindSymbolsResult, Throwable> {
                findSymbols(name, kind)
            }

            return result
        } catch (e: Exception) {
            log.error("Error finding symbols", e)
            return FindSymbolsResult(
                false,
                "Error: Failed to find symbols - ${e.message}",
                emptyList()
            )
        }
    }

    private fun findSymbols(name: String, kind: String?): FindSymbolsResult {
        val projectBase = PsiToolUtil.getProjectBase(currentProject)
        if (projectBase == null) {
            return FindSymbolsResult(
                false,
                "Error: Project base directory not found.",
                emptyList()
            )
        }

        val scope = GlobalSearchScope.projectScope(currentProject)
        val symbols = mutableListOf<SymbolInfo>()

        val helper = PsiSearchHelper.getInstance(currentProject)
        helper.processElementsWithWord(
            { element, _ -> processFoundElement(element, symbols, kind, projectBase) },
            scope, name, UsageSearchContext.IN_CODE, true
        )

        if (symbols.isEmpty()) {
            return FindSymbolsResult(
                true,
                "No symbol definitions found matching: $name",
                emptyList()
            )
        }

        val message = "Found ${symbols.size} symbol definition(s)"

        return FindSymbolsResult(
            true,
            message,
            symbols
        )
    }

    private fun processFoundElement(
        element: PsiElement,
        results: MutableList<SymbolInfo>,
        kind: String?,
        projectBase: VirtualFile
    ): Boolean {
        val parent = element.parent
        if (parent !is PsiNameIdentifierOwner) {
            return results.size < MAX_RESULTS
        }
        val nameId = parent.nameIdentifier
        if (nameId == null || nameId.textRange != element.textRange) {
            return results.size < MAX_RESULTS
        }
        if (matchesKind(parent, kind)) {
            val formatted = formatSymbol(parent, projectBase)
            if (formatted != null) {
                results.add(formatted)
            }
        }
        return results.size < MAX_RESULTS
    }

    private fun matchesKind(owner: PsiNameIdentifierOwner, kind: String?): Boolean {
        if (kind.isNullOrBlank()) return true
        val elementKind = PsiToolUtil.getElementKind(owner)
        return kind.equals(elementKind, ignoreCase = true)
    }

    private fun formatSymbol(owner: PsiNameIdentifierOwner, projectBase: VirtualFile): SymbolInfo? {
        val location = PsiToolUtil.formatLocation(owner, projectBase)
        if (location == null) return null

        val elementKind = PsiToolUtil.getElementKind(owner)
        val symbolName = owner.name ?: return null

        return SymbolInfo(symbolName, elementKind, location)
    }
}