package io.matrix.ide.plugin.tool.psi

import com.intellij.openapi.application.ReadAction
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiNameIdentifierOwner
import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.ide.plugin.tool.AbstractIntellijTool
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import org.slf4j.LoggerFactory

data class FindDocSymbolsParams(
    @P("File path relative to project root")
    val file: String? = null
) : ToolParams()

data class DocumentSymbolsResult(
    @P("Success status of the operation")
    val success: Boolean,
    @P("Message about the operation result")
    val message: String,
    @P("List of symbols found in the document")
    val symbols: List<SymbolInfo>
) : ToolReturn()

class FindDocSymbolsTool : AbstractIntellijTool<FindDocSymbolsParams, DocumentSymbolsResult>("find_doc_symbols") {
    private val log = LoggerFactory.getLogger(FindDocSymbolsTool::class.java)

    companion object {
        const val MAX_SYMBOLS = 200
    }

    @Tool(
        name = "document_symbols",
        value = ["List all symbol definitions in a file with their kind (class, method, field) and line numbers, preserving nesting structure."]
    )
    override fun execute(params: FindDocSymbolsParams): DocumentSymbolsResult {
        try {
            val filePath = params.file
            if (filePath.isNullOrBlank()) {
                return DocumentSymbolsResult(
                    false,
                    "Error: 'file' parameter is required.",
                    emptyList()
                )
            }

            val result = ReadAction.compute<DocumentSymbolsResult, Throwable> {
                listSymbols(filePath)
            }

            return result
        } catch (e: Exception) {
            log.error("Error listing document symbols", e)
            return DocumentSymbolsResult(
                false,
                "Error: Failed to list symbols - ${e.message}",
                emptyList()
            )
        }
    }

    private fun listSymbols(filePath: String): DocumentSymbolsResult {
        val psiFile = PsiToolUtil.resolvePsiFile(currentProject, filePath)
        if (psiFile == null) {
            return DocumentSymbolsResult(
                false,
                "Error: File not found or cannot be parsed: $filePath",
                emptyList()
            )
        }

        val symbols = mutableListOf<SymbolInfo>()
        collectSymbols(psiFile, symbols, 0)

        if (symbols.isEmpty()) {
            return DocumentSymbolsResult(
                true,
                "No symbols found in: $filePath",
                emptyList()
            )
        }

        val message = if (symbols.size >= MAX_SYMBOLS) {
            "Found ${symbols.size} symbols (showing first $MAX_SYMBOLS)"
        } else {
            "Found ${symbols.size} symbols"
        }

        return DocumentSymbolsResult(true, message, symbols)
    }

    private fun collectSymbols(element: PsiElement, results: MutableList<SymbolInfo>, depth: Int) {
        if (results.size >= MAX_SYMBOLS) return

        if (element is PsiNameIdentifierOwner && element.name != null) {
            val kind = PsiToolUtil.getElementKind(element)
            val line = PsiToolUtil.getLineNumber(element)
            results.add(SymbolInfo(element.name!!, kind))
        }

        for (child in element.children) {
            if (results.size >= MAX_SYMBOLS) return
            val nextDepth = if (element is PsiNameIdentifierOwner) depth + 1 else depth
            collectSymbols(child, results, nextDepth)
        }
    }
}