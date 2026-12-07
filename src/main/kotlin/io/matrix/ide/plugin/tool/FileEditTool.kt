package io.matrix.ide.plugin.tool

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.attribute.BasicFileAttributes
import java.util.concurrent.ConcurrentHashMap
import java.util.regex.Matcher
import java.util.regex.Pattern

// 读取文件状态类
@Serializable
data class FileReadState(
    val content: String,
    val timestamp: Long,
    val offset: Int?,
    val limit: Int?,
    val isPartialView: Boolean
)

// 编辑文件的参数类
@Serializable
data class FileEditParams(
    @P("The path to the file to edit")
    val filePath: String,
    @P("The string to search for in the file")
    val oldString: String,
    @P("The new string to replace the old string with")
    val newString: String,
    @P("Whether to replace all occurrences of the string")
    val replaceAll: Boolean = false
) : ToolParams()

// 工具执行结果类
@Serializable
data class FileEditResult(
    @P("The path to the edited file")
    val filePath: String,
    @P("The string that was replaced")
    val oldString: String,
    @P("The new string that replaced the old string")
    val newString: String,
    @P("The original content of the file")
    val originalFile: String,
    @P("The structured patch showing changes")
    val structuredPatch: String,
    @P("Whether the file was modified by the user")
    val userModified: Boolean,
    @P("Whether all occurrences were replaced")
    val replaceAll: Boolean
) : ToolReturn()

// 文件元数据类
data class FileMetadata(
    val content: String,
    val fileExists: Boolean,
    val encoding: String,
    val lineEndings: LineEndingType
)

// 行尾类型枚举
enum class LineEndingType {
    LF, CRLF, CR
}

class FileEditTool : AbstractIntellijTool<FileEditParams, FileEditResult>("edit_file") {
    private val log = LoggerFactory.getLogger(FileEditTool::class.java)

    // 文件大小限制：1GB
    private val maxEditFileSize = 1024L * 1024L * 1024L

    // 注册文件读取状态
    fun registerFileReadState(filePath: String, content: String, timestamp: Long, offset: Int?, limit: Int?) {
        val isPartialView = offset != null || limit != null
        readFileState[filePath] = FileReadState(content, timestamp, offset, limit, isPartialView)
    }

    // 读取文件状态缓存
    private val readFileState = ConcurrentHashMap<String, FileReadState>()

    // 编辑文件工具方法
    @Tool(
        name = "edit_file",
        value = ["Edit content in a file. Supports replacing strings and creating new files."]
    )
    override fun execute(params: FileEditParams): FileEditResult {
        try {
            val filePath = params.filePath
            val oldString = params.oldString
            val newString = params.newString
            val replaceAll = params.replaceAll

            // 验证参数
            if (filePath.isNullOrEmpty()) {
                throw IllegalArgumentException("file_path is required")
            }

            if (oldString.isNullOrEmpty()) {
                throw IllegalArgumentException("old_string is required")
            }

            if (newString.isNullOrEmpty()) {
                throw IllegalArgumentException("new_string is required")
            }

            // 解析文件路径
            val path = Paths.get(currentProject?.basePath, filePath).toAbsolutePath()
            val absoluteFilePath = path.toString()

            // 检查文件大小
            if (Files.exists(path)) {
                val attrs = Files.readAttributes(path, BasicFileAttributes::class.java)
                if (attrs.size() > maxEditFileSize) {
                    throw IllegalArgumentException("File is too large to edit. Maximum editable file size is 1GB.")
                }
            }

            // 确保父目录存在
            val parentDir = path.parent
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir)
            }

            // 读取文件内容
            val metadata = readFileForEdit(absoluteFilePath)
            val originalFileContents = metadata.content
            val fileExists = metadata.fileExists
            val encoding = metadata.encoding
            val lineEndings = metadata.lineEndings

            // 处理空文件创建
            if (!fileExists && oldString.isEmpty()) {
                // 创建新文件
                writeTextContent(absoluteFilePath, newString, encoding, lineEndings)

                // 更新读取状态
                readFileState[absoluteFilePath] =
                    FileReadState(newString, System.currentTimeMillis(), null, null, false)

                // 生成结果
                return FileEditResult(
                    filePath = filePath,
                    oldString = oldString,
                    newString = newString,
                    originalFile = "",
                    structuredPatch = generatePatch("", newString),
                    userModified = false,
                    replaceAll = replaceAll
                )
            }

            // 查找实际的旧字符串（处理引号规范化）
            val actualOldString = findActualString(originalFileContents, oldString)
                ?: throw IllegalArgumentException("String to replace not found in file: $oldString")

            // 检查是否有多个匹配但 replace_all 为 false
            val matches = countMatches(originalFileContents, actualOldString)
            if (matches > 1 && !replaceAll) {
                throw IllegalArgumentException("Found $matches matches of the string to replace, but replace_all is false. To replace all occurrences, set replace_all to true. To replace only one occurrence, please provide more context to uniquely identify the instance.")
            }

            // 生成更新后的文件内容
            val updatedFile = if (replaceAll) {
                originalFileContents.replace(actualOldString, newString)
            } else {
                originalFileContents.replaceFirst(
                    Pattern.quote(actualOldString).toRegex(),
                    Matcher.quoteReplacement(newString)
                )
            }

            // 写入文件
            writeTextContent(absoluteFilePath, updatedFile, encoding, lineEndings)

            // 更新读取状态
            readFileState[absoluteFilePath] = FileReadState(updatedFile, System.currentTimeMillis(), null, null, false)

            // 生成补丁
            val patch = generatePatch(originalFileContents, updatedFile)

            // 生成结果
            return FileEditResult(
                filePath = filePath,
                oldString = actualOldString,
                newString = newString,
                originalFile = originalFileContents,
                structuredPatch = patch,
                userModified = false,
                replaceAll = replaceAll
            )
        } catch (e: Exception) {
            log.error("Error editing file: {}", e.message, e)
            throw RuntimeException("Error editing file: ${e.message}", e)
        }
    }

    // 读取文件内容
    private fun readFileForEdit(absoluteFilePath: String): FileMetadata {
        val path = Paths.get(absoluteFilePath)
        try {
            // 读取文件内容
            val bytes = Files.readAllBytes(path)

            // 检测编码
            val encoding = detectEncoding(bytes)

            // 读取内容
            val content = String(bytes, charset(encoding))

            // 检测行尾类型
            val lineEndings = detectLineEndings(content)

            return FileMetadata(content, true, encoding, lineEndings)
        } catch (e: NoSuchFileException) {
            return FileMetadata("", false, "UTF-8", LineEndingType.LF)
        }
    }

    // 写入文件内容
    private fun writeTextContent(
        absoluteFilePath: String,
        content: String,
        encoding: String,
        lineEndings: LineEndingType
    ) {
        // 根据行尾类型调整内容
        val adjustedContent = adjustLineEndings(content, lineEndings)

        // 写入文件
        Files.write(Paths.get(absoluteFilePath), adjustedContent.toByteArray(charset(encoding)))
    }

    // 检测文件编码
    private fun detectEncoding(bytes: ByteArray): String {
        // 检测 UTF-16 LE
        if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
            return "UTF-16LE"
        }
        // 检测 UTF-16 BE
        if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
            return "UTF-16BE"
        }
        // 检测 UTF-8 BOM
        if (bytes.size >= 3 && bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()) {
            return "UTF-8"
        }
        // 默认 UTF-8
        return "UTF-8"
    }

    // 检测行尾类型
    private fun detectLineEndings(content: String): LineEndingType {
        return when {
            content.contains("\r\n") -> LineEndingType.CRLF
            content.contains("\r") -> LineEndingType.CR
            else -> LineEndingType.LF
        }
    }

    // 调整行尾类型
    private fun adjustLineEndings(content: String, lineEndings: LineEndingType): String {
        // 先统一转换为 LF
        var adjustedContent = content.replace("\r\n", "\n").replace("\r", "\n")

        // 根据目标行尾类型转换
        return when (lineEndings) {
            LineEndingType.CRLF -> adjustedContent.replace("\n", "\r\n")
            LineEndingType.CR -> adjustedContent.replace("\n", "\r")
            LineEndingType.LF -> adjustedContent
        }
    }

    // 查找实际的旧字符串（处理引号规范化）
    private fun findActualString(fileContent: String, oldString: String): String? {
        // 简单实现：直接返回 oldString
        // 实际实现应该处理引号规范化等情况
        return if (fileContent.contains(oldString)) oldString else null
    }

    // 计算字符串在文件中出现的次数
    private fun countMatches(fileContent: String, searchString: String): Int {
        var count = 0
        var index = 0
        while (fileContent.indexOf(searchString, index).also { index = it } != -1) {
            count++
            index += searchString.length
        }
        return count
    }

    // 生成补丁
    private fun generatePatch(originalContent: String, updatedContent: String): String {
        val patch = StringBuilder()
        patch.append("--- Original\n")
        patch.append("+++ Updated\n")
        patch.append("@@ -1,${originalContent.lines().size} +1,${updatedContent.lines().size} @@\n")

        val originalLines = originalContent.lines()
        val updatedLines = updatedContent.lines()

        val maxLines = maxOf(originalLines.size, updatedLines.size)
        for (i in 0 until maxLines) {
            if (i < originalLines.size) {
                patch.append("-").append(originalLines[i]).append("\n")
            }
            if (i < updatedLines.size) {
                patch.append("+").append(updatedLines[i]).append("\n")
            }
        }

        return patch.toString()
    }
}