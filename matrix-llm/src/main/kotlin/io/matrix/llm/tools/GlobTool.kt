package io.matrix.llm.tools

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.file.FileManager
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory
import java.io.IOException
import java.nio.file.*
import java.nio.file.attribute.BasicFileAttributes
import java.util.regex.PatternSyntaxException

// 工具执行结果类
@Serializable
data class GlobResult(
    @P("The search result as a formatted string")
    val content: String
) : ToolReturn()

// 工具参数类
@Serializable
data class GlobParams(
    @P("The glob pattern to search for (e.g., '*.java' or 'src/**/*.kt')")
    val pattern: String,
    @P("The directory path to search in (defaults to current directory)")
    val path: String? = null
) : ToolParams()

class GlobTool : ToolCommand<GlobParams, GlobResult>("glob") {
    private val log = LoggerFactory.getLogger(GlobTool::class.java)
    private val DEFAULT_MAX_RESULTS = 2000
    private val FORBIDDEN_BROAD_PATTERNS = setOf(
        "**/*", "**/**", "*", "**"
    )

    // 匹配信息类
    data class FileInfo(val path: String, val modifiedTime: java.time.Instant)

    // 验证路径
    private fun validateAndResolvePath(path: String, rootPath: Path): Path {
        // 标准化路径
        var normalizedPath = path
        if (!normalizedPath.startsWith("/")) {
            normalizedPath = "/$normalizedPath"
        }

        // 检查路径遍历
        if (normalizedPath.contains("..") || normalizedPath.contains("~")) {
            throw IOException("Path traversal not allowed")
        }

        // 转换虚拟路径为文件系统路径
        val relative = normalizedPath.substring(1) // 移除前导/
        val fullPath = rootPath.resolve(relative).normalize()

        // 确保路径在根目录内
        if (!fullPath.startsWith(rootPath)) {
            throw IOException("Path outside root directory: $path")
        }

        return fullPath
    }

    // 查找文件的工具方法
    @Tool(
        name = "glob",
        value = ["Fast file pattern matching tool that works with any codebase size. Supports glob patterns like **/*.js or src/**/*.ts. Returns matching file paths sorted by modification time (max 2000 results). Use a specific pattern; **/* is not allowed. Use this tool when you need to find files by name patterns."]
    )
    override fun execute(params: GlobParams): GlobResult {
        try {
            val pattern = params.pattern?.trim() ?: ""
            val path = params.path ?: "/"

            if (pattern.isEmpty()) {
                return GlobResult("Error: Pattern is required")
            }

            if (FORBIDDEN_BROAD_PATTERNS.contains(pattern)) {
                return GlobResult("Error: Pattern '$pattern' matches all files and is not allowed (would return too many results). Use a more specific pattern, e.g. **/*.java, src/**/*.ts, or **/pom.xml.")
            }

            // 确定根目录
            val rootPath = Paths.get(FileManager.workDir).toAbsolutePath().normalize()
            val basePath = validateAndResolvePath(path, rootPath)

            if (!Files.exists(basePath) || !Files.isDirectory(basePath)) {
                return GlobResult("No files found")
            }

            // 使用 PathMatcher 进行 glob 模式匹配
            val matcher = FileSystems.getDefault().getPathMatcher("glob:$pattern")
            val matchingFiles = mutableListOf<FileInfo>()
            var truncated = false

            Files.walkFileTree(basePath, object : SimpleFileVisitor<Path>() {
                override fun visitFile(file: Path, attrs: BasicFileAttributes): FileVisitResult {
                    if (matchingFiles.size >= DEFAULT_MAX_RESULTS) {
                        truncated = true
                        return FileVisitResult.TERMINATE
                    }

                    val relativePath = basePath.relativize(file)
                    if (matcher.matches(relativePath)) {
                        try {
                            val virtualPath = rootPath.relativize(file).toString().replace("\\", "/")
                            val modifiedTime = attrs.lastModifiedTime().toInstant()
                            matchingFiles.add(FileInfo(virtualPath, modifiedTime))
                        } catch (e: Exception) {
                            // 跳过无法处理的文件
                        }
                    }

                    return FileVisitResult.CONTINUE
                }

                override fun visitFileFailed(file: Path, exc: IOException): FileVisitResult {
                    // 跳过无法访问的文件
                    return FileVisitResult.CONTINUE
                }
            })

            if (matchingFiles.isEmpty()) {
                return GlobResult("No files found")
            }

            // 按修改时间排序（最近的在前）
            matchingFiles.sortByDescending { it.modifiedTime }

            var result = matchingFiles.map { it.path }.joinToString("\n")
            if (truncated) {
                result += "\n(Truncated at $DEFAULT_MAX_RESULTS results; use a more specific pattern to reduce matches.)"
            }

            // 记录事件
            log.info(
                "Glob search completed: pattern={}, path={}, found={} files",
                pattern,
                path,
                matchingFiles.size
            )

            return GlobResult(result)
        } catch (e: PatternSyntaxException) {
            return GlobResult("Error: Invalid glob pattern syntax - ${e.description}")
        } catch (e: InvalidPathException) {
            return GlobResult("Error: Invalid path format - ${e.reason}")
        } catch (e: IOException) {
            return GlobResult("Error: I/O error - ${e.message}")
        } catch (e: Exception) {
            return GlobResult("Error: Unexpected error occurred - ${e.message}")
        }
    }
}