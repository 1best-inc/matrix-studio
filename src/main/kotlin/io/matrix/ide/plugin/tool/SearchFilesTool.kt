package io.matrix.ide.plugin.tool

import com.intellij.openapi.application.ReadAction
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.openapi.vfs.VirtualFile
import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.nio.file.FileSystems
import java.nio.file.PathMatcher
import java.util.regex.Pattern

class SearchFilesTool : AbstractIntellijTool<SearchFilesParams, SearchFilesResult>("search_files") {
    private val log = LoggerFactory.getLogger(SearchFilesTool::class.java)

    companion object {
        const val MAX_RESULTS = 50
        const val MAX_LINE_LENGTH = 200
        val SKIP_DIRS = setOf(
            ".git", "node_modules", "build", "out", "target", ".idea", "bin", ".gradle"
        )

        fun compilePattern(patternStr: String): Pattern? {
            return try {
                Pattern.compile(patternStr, Pattern.CASE_INSENSITIVE)
            } catch (e: Exception) {
                null
            }
        }

        fun resolveSearchDir(path: String?, projectBase: VirtualFile): VirtualFile? {
            if (path.isNullOrBlank() || path == ".") {
                return projectBase
            }
            return projectBase.findFileByRelativePath(path)
        }

        fun isBinaryFile(file: VirtualFile): Boolean {
            val extension = file.extension ?: return false
            return setOf(
                "jar", "class", "png", "jpg", "jpeg", "gif", "ico", "svg",
                "zip", "gz", "tar", "bin", "exe", "dll", "so", "dylib",
                "pdf", "woff", "woff2", "ttf", "eot"
            ).contains(extension.lowercase())
        }
    }

    @Tool(
        name = "search_files",
        value = ["Search files in the project by content pattern. Supports regex patterns, path restriction, and file pattern filtering."]
    )
    override fun execute(params: SearchFilesParams): SearchFilesResult {
        try {
            val patternStr = params.pattern
            val path = params.path
            val filePattern = params.filePattern

            if (patternStr.isNullOrBlank()) {
                return SearchFilesResult(false, "Error: 'pattern' parameter is required.", emptyList())
            }

            val regex = compilePattern(patternStr)
            if (regex == null) {
                return SearchFilesResult(false, "Error: Invalid regex pattern: $patternStr", emptyList())
            }

            val fileMatcher = filePattern?.let {
                FileSystems.getDefault().getPathMatcher("glob:$it")
            }

            val result = ReadAction.compute<SearchFilesResult, Throwable> {
                searchFiles(patternStr, path, regex, fileMatcher, projectBaseDir)
            }

            return result
        } catch (e: Exception) {
            log.error("Error searching files", e)
            return SearchFilesResult(false, "Error: Failed to search files - ${e.message}", emptyList())
        }
    }

    private fun searchFiles(
        patternStr: String,
        path: String?,
        regex: Pattern,
        fileMatcher: PathMatcher?,
        projectBase: VirtualFile?
    ): SearchFilesResult {
        if (projectBase == null) {
            return SearchFilesResult(false, "Error: Project base directory not found.", emptyList())
        }

        val searchDir = resolveSearchDir(path, projectBase)
        if (searchDir == null) {
            return SearchFilesResult(false, "Error: Directory not found: ${path ?: "."}", emptyList())
        }
        if (!isAncestor(projectBase, searchDir)) {
            return SearchFilesResult(false, "Error: Access denied - path is outside the project root.", emptyList())
        }

        val matches = mutableListOf<FileMatch>()
        searchInDirectory(searchDir, projectBase, regex, fileMatcher, matches)

        if (matches.isEmpty()) {
            return SearchFilesResult(true, "No matches found for pattern: $patternStr", emptyList())
        }

        val truncatedMatches = if (matches.size >= MAX_RESULTS) {
            matches.take(MAX_RESULTS)
        } else {
            matches
        }

        val message = if (matches.size >= MAX_RESULTS) {
            "Found ${matches.size} matches (showing first $MAX_RESULTS)"
        } else {
            "Found ${matches.size} matches"
        }

        return SearchFilesResult(true, message, truncatedMatches)
    }

    private fun searchInDirectory(
        dir: VirtualFile,
        projectBase: VirtualFile,
        regex: Pattern,
        fileMatcher: PathMatcher?,
        matches: MutableList<FileMatch>
    ) {
        if (matches.size >= MAX_RESULTS) return

        val children = dir.children ?: return

        for (child in children) {
            if (matches.size >= MAX_RESULTS) return

            if (child.isDirectory) {
                if (SKIP_DIRS.contains(child.name)) continue
                searchInDirectory(child, projectBase, regex, fileMatcher, matches)
            } else {
                if (isBinaryFile(child)) continue
                if (fileMatcher != null && !fileMatcher.matches(java.nio.file.Path.of(child.name))) continue

                searchInFile(child, projectBase, regex, matches)
            }
        }
    }

    private fun searchInFile(
        file: VirtualFile,
        projectBase: VirtualFile,
        regex: Pattern,
        matches: MutableList<FileMatch>
    ) {
        try {
            BufferedReader(
                InputStreamReader(file.inputStream, StandardCharsets.UTF_8)
            ).use { reader ->
                val relativePath = getRelativePath(file, projectBase)
                if (relativePath == null) return

                var line: String?
                var lineNumber = 0
                while (reader.readLine().also { line = it } != null) {
                    lineNumber++
                    if (matches.size >= MAX_RESULTS) return

                    val matcher = regex.matcher(line!!)
                    if (matcher.find()) {
                        val displayLine = if (line!!.length > MAX_LINE_LENGTH) {
                            line!!.substring(0, MAX_LINE_LENGTH) + "..."
                        } else {
                            line!!
                        }
                        matches.add(FileMatch(relativePath, lineNumber, displayLine.trim()))
                    }
                }
            }
        } catch (e: Exception) {
            // Skip files that can't be read
        }
    }

    private fun isAncestor(ancestor: VirtualFile, descendant: VirtualFile): Boolean {
        return VfsUtil.isAncestor(ancestor, descendant, false)
    }

    private fun getRelativePath(file: VirtualFile, ancestor: VirtualFile): String? {
        return VfsUtil.getRelativePath(file, ancestor)
    }
}

@Serializable
data class SearchFilesParams(
    @P("Regular expression pattern to search for in files")
    val pattern: String?,
    @P("Optional path to restrict search to (relative to project root)")
    val path: String? = null,
    @P("Optional file pattern to filter files (glob pattern, e.g., '*.kt')")
    val filePattern: String? = null
) : ToolParams()

@Serializable
data class FileMatch(
    @P("Relative path to the file")
    val path: String,
    @P("Line number where the match was found")
    val lineNumber: Int,
    @P("Line content with the match")
    val line: String
)

@Serializable
data class SearchFilesResult(
    @P("Success status of the operation")
    val success: Boolean,
    @P("Message about the operation result")
    val message: String,
    @P("List of file matches found")
    val matches: List<FileMatch>
) : ToolReturn()