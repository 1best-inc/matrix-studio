package io.matrix.ide.plugin.tool

import com.intellij.openapi.application.ReadAction
import com.intellij.openapi.vfs.VfsUtilCore
import com.intellij.openapi.vfs.VirtualFile
import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory

@Serializable
data class ListFilesParams(
    @P("Optional path to list files from (relative to project root)")
    val path: String? = null,
    @P("Whether to list files recursively")
    val recursive: Boolean? = false
) : ToolParams()

@Serializable
data class FileEntry(
    @P("Relative path to the file or directory")
    val path: String,
    @P("Whether this is a directory")
    val isDirectory: Boolean
)

@Serializable
data class ListFilesResult(
    @P("Success status of the operation")
    val success: Boolean,
    @P("Message about the operation result")
    val message: String,
    @P("List of files and directories")
    val entries: List<FileEntry>
) : ToolReturn()

class ListFilesTool : AbstractIntellijTool<ListFilesParams, ListFilesResult>("list_files") {
    private val log = LoggerFactory.getLogger(ListFilesTool::class.java)

    companion object {
        const val MAX_ENTRIES = 500
        val SKIP_DIRS = setOf(
            ".git", "node_modules", "build", "out", "target", ".idea", "bin", ".gradle"
        )

        fun resolveTargetDir(path: String?, projectBase: VirtualFile): VirtualFile? {
            if (path.isNullOrBlank() || path == ".") {
                return projectBase
            }
            return projectBase.findFileByRelativePath(path)
        }
    }

    @Tool(
        name = "list_files",
        value = ["List files and directories in the project. Supports recursive listing and path restriction."]
    )
    override fun execute(params: ListFilesParams): ListFilesResult {
        try {
            val path = params.path
            val recursive = params.recursive ?: false

            val result = ReadAction.compute<ListFilesResult, Throwable> {
                listFiles(path, recursive, projectBaseDir)
            }

            return result
        } catch (e: Exception) {
            log.error("Error listing files", e)
            return ListFilesResult(
                false,
                "Error: Failed to list files - ${e.message}",
                emptyList()
            )
        }
    }

    private fun listFiles(path: String?, recursive: Boolean, projectBase: VirtualFile?): ListFilesResult {
        if (projectBase == null) {
            return ListFilesResult(
                false,
                "Error: Project base directory not found.",
                emptyList()
            )
        }

        val targetDir = resolveTargetDir(path, projectBase)
        if (targetDir == null) {
            return ListFilesResult(
                false,
                "Error: Directory not found: ${path ?: "."}",
                emptyList()
            )
        }
        if (!targetDir.isDirectory) {
            return ListFilesResult(
                false,
                "Error: Path is not a directory: ${path ?: "."}",
                emptyList()
            )
        }
        if (!isAncestor(projectBase, targetDir)) {
            return ListFilesResult(
                false,
                "Error: Access denied - path is outside the project root.",
                emptyList()
            )
        }

        val entries = mutableListOf<FileEntry>()
        listDirectory(targetDir, projectBase, recursive, entries)

        val truncatedEntries = if (entries.size >= MAX_ENTRIES) {
            entries.take(MAX_ENTRIES)
        } else {
            entries
        }

        val message = if (entries.size >= MAX_ENTRIES) {
            "Found ${entries.size} entries (showing first $MAX_ENTRIES)"
        } else {
            "Found ${entries.size} entries"
        }

        return ListFilesResult(true, message, truncatedEntries)
    }

    private fun listDirectory(
        dir: VirtualFile,
        projectBase: VirtualFile,
        recursive: Boolean,
        entries: MutableList<FileEntry>
    ) {
        if (entries.size >= MAX_ENTRIES) return

        val children = dir.children ?: return

        for (child in children) {
            if (entries.size >= MAX_ENTRIES) return

            val relativePath = getRelativePath(child, projectBase)
            if (relativePath == null) continue

            if (child.isDirectory) {
                appendDirectory(child, relativePath, projectBase, recursive, entries)
            } else {
                entries.add(FileEntry(relativePath, false))
            }
        }
    }

    private fun appendDirectory(
        child: VirtualFile,
        relativePath: String,
        projectBase: VirtualFile,
        recursive: Boolean,
        entries: MutableList<FileEntry>
    ) {
        if (SKIP_DIRS.contains(child.name)) return

        entries.add(FileEntry(relativePath, true))
        if (recursive) {
            listDirectory(child, projectBase, true, entries)
        }
    }

    private fun isAncestor(ancestor: VirtualFile, descendant: VirtualFile): Boolean {
        return VfsUtilCore.isAncestor(ancestor, descendant, false)
    }

    private fun getRelativePath(file: VirtualFile, ancestor: VirtualFile): String? {
        return VfsUtilCore.getRelativePath(file, ancestor)
    }
}