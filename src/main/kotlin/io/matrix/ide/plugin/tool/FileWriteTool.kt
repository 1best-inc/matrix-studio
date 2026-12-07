package io.matrix.ide.plugin.tool

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory
import java.nio.file.Files
import java.nio.file.Paths
import java.util.concurrent.ConcurrentHashMap

// 写入文件的参数类
@Serializable
data class FileWriteParams(
    @P("The path to the file to write")
    val filePath: String?,
    @P("The content to write to the file")
    val content: String?
) : ToolParams()

// 工具执行结果类
data class FileWriteResult(
    @P("The type of operation (create or update)")
    val type: String,
    @P("The path to the file")
    val filePath: String,
    @P("The content written to the file")
    val content: String,
    @P("The structured patch showing changes")
    val structuredPatch: List<Any>,
    @P("The original content of the file (null if newly created)")
    val originalFile: String?
) : ToolReturn()

class FileWriteTool : AbstractIntellijTool<FileWriteParams, FileWriteResult>("write_file") {
    private val log = LoggerFactory.getLogger(FileWriteTool::class.java)

    // 读取文件状态缓存
    private val readFileState = ConcurrentHashMap<String, FileReadState>()

    // 注册文件读取状态
    fun registerFileReadState(filePath: String, content: String, timestamp: Long, offset: Int?, limit: Int?) {
        val isPartialView = offset != null || limit != null
        readFileState[filePath] = FileReadState(content, timestamp, offset, limit, isPartialView)
    }

    // 写入文件工具方法
    @Tool(
        name = "write_file",
        value = ["Write a file to the local filesystem. Supports creating new files and updating existing files."]
    )
    override fun execute(params: FileWriteParams): FileWriteResult {
        try {
            val filePath = params.filePath
            val content = params.content

            // 验证参数
            if (filePath.isNullOrEmpty()) {
                throw IllegalArgumentException("file_path is required")
            }

            if (content.isNullOrEmpty()) {
                throw IllegalArgumentException("content is required")
            }

            // 解析文件路径
            val path = Paths.get(currentProject?.basePath, filePath).toAbsolutePath()
            val absoluteFilePath = path.toString()

            // 确保父目录存在
            val parentDir = path.parent
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir)
            }

            // 检查文件是否存在
            val fileExists = Files.exists(path)

            // 读取原始文件内容
            val originalFile = if (fileExists) Files.readString(path) else null

            // 写入文件
            Files.write(path, content.toByteArray())

            // 更新读取状态
            readFileState[absoluteFilePath] = FileReadState(content, System.currentTimeMillis(), null, null, false)

            // 生成补丁
            val structuredPatch = if (originalFile != null) {
                generatePatch(originalFile, content)
            } else {
                emptyList()
            }

            // 生成结果
            val type = if (fileExists) "update" else "create"
            return FileWriteResult(
                type = type,
                filePath = filePath,
                content = content,
                structuredPatch = structuredPatch,
                originalFile = originalFile
            )
        } catch (e: Exception) {
            log.error("Error writing file: {}", e.message, e)
            throw RuntimeException("Error writing file: ${e.message}", e)
        }
    }

    // 生成补丁
    private fun generatePatch(originalContent: String, updatedContent: String): List<Any> {
        // 简单实现：返回差异描述
        // 实际实现应该生成结构化的补丁
        val patch = mutableListOf<Any>()

        val originalLines = originalContent.lines()
        val updatedLines = updatedContent.lines()

        val maxLines = maxOf(originalLines.size, updatedLines.size)
        for (i in 0 until maxLines) {
            if (i < originalLines.size && i < updatedLines.size) {
                if (originalLines[i] != updatedLines[i]) {
                    patch.add(
                        mapOf(
                            "oldLine" to originalLines[i],
                            "newLine" to updatedLines[i],
                            "lineNumber" to (i + 1)
                        )
                    )
                }
            } else if (i < originalLines.size) {
                patch.add(
                    mapOf(
                        "oldLine" to originalLines[i],
                        "newLine" to null,
                        "lineNumber" to (i + 1)
                    )
                )
            } else if (i < updatedLines.size) {
                patch.add(
                    mapOf(
                        "oldLine" to null,
                        "newLine" to updatedLines[i],
                        "lineNumber" to (i + 1)
                    )
                )
            }
        }

        return patch
    }
}