package io.matrix.ide.plugin.tool.psi

import com.intellij.openapi.application.ReadAction
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiNameIdentifierOwner
import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.ide.plugin.tool.AbstractIntellijTool
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import org.slf4j.LoggerFactory

data class FindDefinitionParams(
    @P("File path relative to project root")
    val file: String? = null,
    @P("1-based line number where the symbol is used")
    val line: Int? = null,
    @P("Optional column number where the symbol is used")
    val column: Int? = null,
    @P("Optional symbol name to find definition for")
    val symbol: String? = null
) : ToolParams()

data class FindDefinitionResult(
    @P("Success status of the operation")
    val success: Boolean,
    @P("Message about the operation result")
    val message: String,
    @P("Name of the symbol")
    val symbolName: String?,
    @P("Kind of the symbol (class, method, field, etc.)")
    val symbolKind: String?,
    @P("Location of the definition (path:line)")
    val location: String?
) : ToolReturn()

class FindDefinitionTool : AbstractIntellijTool<FindDefinitionParams, FindDefinitionResult>("find_definition") {
    private val log = LoggerFactory.getLogger(FindDefinitionTool::class.java)

    @Tool(
        name = "find_definition",
        value = ["Navigate from a symbol usage to its definition. Given a file, line, and optional column, resolves the symbol reference at that location and returns the definition's location."]
    )
    override fun execute(params: FindDefinitionParams): FindDefinitionResult {
        try {
            val filePath = params.file
            val line = params.line ?: -1
            val column = params.column ?: -1
            val symbol = params.symbol

            if (filePath.isNullOrBlank()) {
                return FindDefinitionResult(
                    false,
                    "Error: 'file' parameter is required.",
                    null,
                    null,
                    null
                )
            }
            if (line < 1) {
                return FindDefinitionResult(
                    false,
                    "Error: 'line' parameter is required (1-based line number).",
                    null,
                    null,
                    null
                )
            }

            val result = ReadAction.compute<FindDefinitionResult, Throwable> {
                findDefinition(filePath, line, column, symbol)
            }

            return result
        } catch (e: Exception) {
            log.error("Error finding definition", e)
            return FindDefinitionResult(
                false,
                "Error: Failed to find definition - ${e.message}",
                null,
                null,
                null
            )
        }
    }

    private fun findDefinition(filePath: String, line: Int, column: Int, symbol: String?): FindDefinitionResult {
        val projectBase = PsiToolUtil.getProjectBase(currentProject)
        if (projectBase == null) {
            return FindDefinitionResult(
                false,
                "Error: Project base directory not found.",
                null,
                null,
                null
            )
        }

        val psiFile = PsiToolUtil.resolvePsiFile(currentProject, filePath)
        if (psiFile == null) {
            return FindDefinitionResult(
                false,
                "Error: File not found or cannot be parsed: $filePath",
                null,
                null,
                null
            )
        }

        // Try to find the element at the specific position
        val resolved = resolveAtPosition(psiFile, line, column, symbol)

        if (resolved == null) {
            return FindDefinitionResult(
                false,
                "Error: Could not resolve symbol at $filePath:$line${if (symbol != null) " for '$symbol'" else ""}. Ensure the position points to a symbol reference or usage.",
                null,
                null,
                null
            )
        }

        // Get the navigation element (the actual definition)
        val definition = resolved.navigationElement ?: resolved

        val location = PsiToolUtil.formatLocation(definition, projectBase)
        if (location == null) {
            return FindDefinitionResult(
                false,
                "Error: Could not determine location of the definition.",
                null,
                null,
                null
            )
        }

        val name = (definition as? PsiNameIdentifierOwner)?.name ?: definition.text
        val kind = (definition as? PsiNameIdentifierOwner)?.let { PsiToolUtil.getElementKind(it) } ?: "symbol"

        return FindDefinitionResult(
            true,
            "Definition found for '${name ?: "<unnamed>"}'",
            name,
            kind,
            location
        )
    }

    /**
     * Tries to resolve a symbol at the given position using multiple strategies:
     * 1. If column is given, find element at exact offset and resolve its reference
     * 2. Walk elements on the line looking for resolvable references
     * 3. Check if a named element on the line is itself the definition
     */
    private fun resolveAtPosition(psiFile: PsiFile, line: Int, column: Int, symbol: String?): PsiElement? {
        val fromColumn = resolveAtColumn(psiFile, line, column)
        if (fromColumn != null) return fromColumn

        val fromLine = resolveBySearchingLine(psiFile, line, symbol)
        if (fromLine != null) return fromLine

        return PsiToolUtil.findNamedElementOnLine(psiFile, line, symbol)
    }

    /** Strategy 1: resolve the element at the exact column offset. */
    private fun resolveAtColumn(psiFile: PsiFile, line: Int, column: Int): PsiElement? {
        if (column <= 0) return null
        val lineOffset = PsiToolUtil.lineToOffset(psiFile, line)
        if (lineOffset < 0) return null
        val element = psiFile.findElementAt(lineOffset + column - 1)
        if (element == null) return null
        return resolveElement(element)
    }

    /** Strategy 2: walk all elements on the line and return the first resolvable reference. */
    private fun resolveBySearchingLine(psiFile: PsiFile, line: Int, symbol: String?): PsiElement? {
        val startOffset = PsiToolUtil.lineToOffset(psiFile, line)
        val endOffset = PsiToolUtil.lineEndOffset(psiFile, line)
        if (startOffset < 0 || endOffset < 0) return null

        var offset = startOffset
        while (offset <= endOffset) {
            val element = psiFile.findElementAt(offset)
            if (element == null) {
                offset++
                continue
            }

            // Skip if looking for a specific symbol and this doesn't match
            if (symbol != null && symbol != element.text) {
                offset = element.textRange.endOffset
                continue
            }

            val resolved = resolveElement(element)
            if (resolved != null) return resolved

            // Skip to end of this element to avoid processing it multiple times
            offset = element.textRange.endOffset
        }
        return null
    }

    /**
     * Tries to resolve the given element's reference to its target definition.
     */
    private fun resolveElement(element: PsiElement): PsiElement? {
        // Check the element's own reference
        val ref = element.reference
        if (ref != null) {
            val target = ref.resolve()
            if (target != null && target != element) return target
        }

        // Check the parent's reference (e.g., for qualified names)
        val parent = element.parent
        if (parent != null) {
            val parentRef = parent.reference
            if (parentRef != null) {
                val target = parentRef.resolve()
                if (target != null && target != parent) return target
            }
        }

        return null
    }
}