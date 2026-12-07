package io.matrix.ide.plugin.tool

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.*
import java.util.concurrent.ConcurrentHashMap

@Serializable
sealed interface FileResult

// 读取文件的参数类
@Serializable
data class FileReadParams(
    @P("The path to the file to read")
    val filePath: String,
    @P("The starting line number (1-indexed, default: 1)")
    val offset: Int? = 1,
    @P("Maximum number of lines to read")
    val limit: Int? = null,
    @P("Page range for PDF files (e.g., '1-3' or '1,3,5')")
    val pages: String? = null
) : ToolParams()

// 文本文件结果类
@Serializable
data class TextFileResult(
    @P("The path to the file")
    val filePath: String,
    @P("The content of the file")
    val content: String,
    @P("Number of lines read")
    val numLines: Int,
    @P("The starting line number")
    val startLine: Int,
    @P("Total number of lines in the file")
    val totalLines: Int
) : ToolReturn(), FileResult

// 图像尺寸类
@Serializable
data class ImageDimensions(
    @P("Original width of the image")
    val originalWidth: Int?,
    @P("Original height of the image")
    val originalHeight: Int?,
    @P("Display width of the image")
    val displayWidth: Int?,
    @P("Display height of the image")
    val displayHeight: Int?
)

// 图像文件结果类
@Serializable
data class ImageFileResult(
    @P("Base64 encoded image data")
    val base64: String,
    @P("The MIME type of the image")
    val type: String,
    @P("Original size of the image in bytes")
    val originalSize: Long,
    @P("Dimensions of the image")
    val dimensions: ImageDimensions?
) : ToolReturn(), FileResult

// PDF 文件结果类
@Serializable
data class PDFFileResult(
    @P("The path to the PDF file")
    val filePath: String,
    @P("Base64 encoded PDF data")
    val base64: String,
    @P("Original size of the PDF in bytes")
    val originalSize: Long
) : ToolReturn(), FileResult

// 工具执行结果类
@Serializable
data class FileReadResult(
    @P("The type of file (text, image, pdf, or notebook)")
    val type: String = "text",
    @P("The file content as an appropriate type")
    val file: FileResult? = null,
) : ToolReturn()

class FileReadTool : AbstractIntellijTool<FileReadParams, FileReadResult>("read_file") {
    private val log = LoggerFactory.getLogger(FileReadTool::class.java)

    // 支持的图像扩展名
    private val imageExtensions = setOf("png", "jpg", "jpeg", "gif", "webp")

    // 支持的 PDF 扩展名
    private val pdfExtensions = setOf("pdf")

    // 支持的 Notebook 扩展名
    private val notebookExtensions = setOf("ipynb")

    // 设备文件路径，这些文件会导致进程阻塞或产生无限输出
    private val blockedDevicePaths = setOf(
        "/dev/zero", "/dev/random", "/dev/urandom", "/dev/full",
        "/dev/stdin", "/dev/tty", "/dev/console",
        "/dev/stdout", "/dev/stderr",
        "/dev/fd/0", "/dev/fd/1", "/dev/fd/2"
    )

    // 文件读取状态缓存
    private val readFileState = ConcurrentHashMap<String, FileReadState>()

    // 文件读取监听器接口
    fun interface FileReadListener {
        fun onFileRead(filePath: String, content: String)
    }

    // 文件读取监听器
    private val fileReadListeners = mutableListOf<FileReadListener>()

    // 注册文件读取监听器
    fun registerFileReadListener(listener: FileReadListener) {
        fileReadListeners.add(listener)
    }

    // 移除文件读取监听器
    fun removeFileReadListener(listener: FileReadListener) {
        fileReadListeners.remove(listener)
    }

    // 读取文件工具方法
    @Tool(
        name = "read_file",
        value = ["Read content from a file. Supports text files, images, PDFs, and notebooks."]
    )
    override fun execute(params: FileReadParams): FileReadResult {
        try {
            val filePath = params.filePath
            val offset = params.offset
            val limit = params.limit
            val pages = params.pages

            // 验证参数
            if (filePath.isNullOrEmpty()) {
                throw IllegalArgumentException("file_path is required")
            }

            // 解析参数
            val startOffset = offset ?: 1
            val lineLimit = limit
            val pageRange = pages

            // 解析文件路径
            val path = Paths.get(currentProject?.basePath, filePath).toAbsolutePath()
            val fullFilePath = path.toString()

            // 检查是否是被阻止的设备文件
            if (isBlockedDevicePath(fullFilePath)) {
                throw IllegalArgumentException("Cannot read device file: $fullFilePath")
            }

            // 获取文件扩展名
            val ext = getFileExtension(fullFilePath).lowercase()

            // 检查文件是否存在
            if (!Files.exists(path)) {
                return FileReadResult(ext)
            }

            // 检查文件是否是常规文件
            if (!Files.isRegularFile(path)) {
                throw IllegalArgumentException("Path is not a regular file: $filePath")
            }

            // 根据文件类型处理
            return when {
                imageExtensions.contains(ext) -> readImage(path)
                pdfExtensions.contains(ext) -> readPDF(path, filePath, pageRange)
                else -> readTextFile(path, filePath, startOffset, lineLimit)
            }
        } catch (e: Exception) {
            log.error("Error reading file: {}", e.message, e)
            throw RuntimeException("Error reading file: ${e.message}", e)
        }
    }

    // 读取文本文件
    private fun readTextFile(path: Path, originalPath: String, offset: Int, limit: Int?): FileReadResult {
        // 读取文件内容
        val allLines = Files.readAllLines(path)
        val totalLines = allLines.size

        // 计算起始行和结束行
        val startLine = maxOf(1, offset)
        val endLine = limit?.let { minOf(startLine + it - 1, totalLines) } ?: totalLines

        // 提取指定范围的行
        val lines = allLines.subList(maxOf(0, startLine - 1), endLine)
        val content = lines.joinToString("\n")

        // 缓存文件读取状态
        val state = FileReadState(
            content = content,
            timestamp = System.currentTimeMillis(),
            offset = startLine,
            limit = limit,
            isPartialView = true
        )
        readFileState[path.toString()] = state

        // 通知监听器
        fileReadListeners.forEach { it.onFileRead(path.toString(), content) }

        // 创建结果
        val fileResult = TextFileResult(
            filePath = originalPath,
            content = content,
            numLines = lines.size,
            startLine = startLine,
            totalLines = totalLines
        )

        return FileReadResult("text", fileResult)
    }

    // 读取图像文件
    private fun readImage(path: Path): FileReadResult {
        // 读取图像文件内容
        val imageBytes = Files.readAllBytes(path)
        val originalSize = imageBytes.size.toLong()

        // 检测图像格式
        val mediaType = detectImageFormat(imageBytes)

        // 转换为 Base64
        val base64 = Base64.getEncoder().encodeToString(imageBytes)

        // 创建结果
        val fileResult = ImageFileResult(
            base64 = base64,
            type = mediaType,
            originalSize = originalSize,
            dimensions = null // 暂不支持获取图像尺寸
        )

        return FileReadResult("image", fileResult)
    }

    // 读取 PDF 文件
    private fun readPDF(path: Path, originalPath: String, pages: String?): FileReadResult {
        // 读取 PDF 文件内容
        val pdfBytes = Files.readAllBytes(path)
        val originalSize = pdfBytes.size.toLong()

        // 转换为 Base64
        val base64 = Base64.getEncoder().encodeToString(pdfBytes)

        // 创建结果
        val fileResult = PDFFileResult(
            filePath = originalPath,
            base64 = base64,
            originalSize = originalSize
        )

        return FileReadResult("pdf", fileResult)
    }

    // 检测图像格式
    private fun detectImageFormat(bytes: ByteArray): String {
        if (bytes.size < 4) {
            return "image/unknown"
        }

        // 检测常见图像格式的魔术数字
        return when {
            bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte() -> "image/jpeg"
            bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte() && bytes[2] == 0x4E.toByte() && bytes[3] == 0x47.toByte() -> "image/png"
            bytes[0] == 0x47.toByte() && bytes[1] == 0x49.toByte() && bytes[2] == 0x46.toByte() -> "image/gif"
            bytes[0] == 0x52.toByte() && bytes[1] == 0x49.toByte() && bytes[2] == 0x46.toByte() && bytes[3] == 0x46.toByte() -> "image/webp"
            else -> "image/unknown"
        }
    }

    // 获取文件扩展名
    private fun getFileExtension(filePath: String): String {
        val lastDotIndex = filePath.lastIndexOf('.')
        return if (lastDotIndex == -1) "" else filePath.substring(lastDotIndex + 1)
    }

    // 检查是否是被阻止的设备文件路径
    private fun isBlockedDevicePath(filePath: String): Boolean {
        if (blockedDevicePaths.contains(filePath)) {
            return true
        }

        // 检查 /proc/self/fd/0-2 和 /proc/<pid>/fd/0-2
        if (filePath.startsWith("/proc/") &&
            (filePath.endsWith("/fd/0") || filePath.endsWith("/fd/1") || filePath.endsWith("/fd/2"))
        ) {
            return true
        }

        return false
    }
}