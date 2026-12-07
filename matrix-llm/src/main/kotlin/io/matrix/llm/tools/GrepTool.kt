package io.matrix.llm.tools

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.file.FileManager
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory
import java.io.IOException
import java.nio.file.*
import java.nio.file.attribute.BasicFileAttributes

// 工具执行结果类
@Serializable
data class GrepResult(
    @P("The search result as a formatted string")
    val content: String
) : ToolReturn()

// 工具参数类
@Serializable
data class GrepParams(
    @P("The regular expression pattern to search for in file contents")
    val pattern: String,
    @P("The directory to search in. If not specified, searches from current directory.")
    val path: String? = null,
    @P("File pattern to filter (e.g., '*.js', '*.{ts,tsx}')")
    val include: String? = null,
    @P("Output format: files_with_matches (default), content, or count")
    val outputMode: String? = "files_with_matches"
) : ToolParams()

class GrepTool : ToolCommand<GrepParams, GrepResult>("grep") {
    private val log = LoggerFactory.getLogger(GrepTool::class.java)

    // 匹配信息类
    data class MatchInfo(val lineNumber: Int, val lineText: String)

    // 搜索文件内容的工具方法
    @Tool(
        name = "grep",
        value = ["Fast content search tool that works with any codebase size. Searches file contents using regular expressions. Supports full regex syntax and filters files by pattern with the include parameter."]
    )
    override fun execute(params: GrepParams): GrepResult {
        try {
            val pattern = params.pattern
            val path = params.path
            val include = params.include
            val outputMode = params.outputMode ?: "files_with_matches"

            // 验证正则表达式
            try {
                Regex(pattern)
            } catch (e: Exception) {
                throw IllegalArgumentException("Invalid regex pattern: ${e.message}")
            }

            // 验证include模式
            if (include != null && !isValidIncludePattern(include)) {
                throw IllegalArgumentException("Invalid include pattern")
            }

            // 确定搜索目录
            val rootPath = Paths.get(FileManager.workDir).toAbsolutePath().normalize()
            val searchPath = path ?: "/"
            val baseFullPath = validateAndResolvePath(searchPath, rootPath)

            if (!Files.exists(baseFullPath)) {
                return GrepResult("No files found at the specified path")
            }

            // 执行Java搜索
            val results = javaSearch(pattern, baseFullPath, include, rootPath)

            if (results.isEmpty()) {
                return GrepResult("No matches found")
            }

            // 格式化结果
            val formattedResult = formatResults(results, outputMode, rootPath)
            return GrepResult(formattedResult)
        } catch (e: Exception) {
            log.error("Error executing grep search: {}", e.message, e)
            throw RuntimeException("Error executing grep search: ${e.message}", e)
        }
    }

    private fun javaSearch(
        pattern: String,
        basePath: Path,
        include: String?,
        rootPath: Path
    ): Map<String, List<MatchInfo>> {
        val results = mutableMapOf<String, MutableList<MatchInfo>>()
        val regex = Regex(pattern)
        val maxFileSizeBytes = 10 * 1024L * 1024L // 10MB

        Files.walkFileTree(basePath, object : SimpleFileVisitor<Path>() {
            override fun visitFile(file: Path, attrs: BasicFileAttributes): FileVisitResult {
                // 检查文件是否匹配include模式
                if (!include.isNullOrEmpty() && !matchIncludePattern(file.fileName.toString(), include)) {
                    return FileVisitResult.CONTINUE
                }

                // 跳过过大的文件
                if (attrs.size() > maxFileSizeBytes) {
                    return FileVisitResult.CONTINUE
                }

                try {
                    val content = Files.readString(file)
                    val lines = content.split("\r?\n")

                    for (i in lines.indices) {
                        val line = lines[i]
                        if (regex.find(line) != null) {
                            val virtualPath = "/" + rootPath.relativize(file).toString().replace("\\", "/")
                            results.computeIfAbsent(virtualPath) { mutableListOf() }
                                .add(MatchInfo(i + 1, line))
                        }
                    }
                } catch (e: Exception) {
                    // 跳过无法读取的文件或二进制文件
                }

                return FileVisitResult.CONTINUE
            }

            override fun visitFileFailed(file: Path, exc: IOException): FileVisitResult {
                // 跳过无法访问的文件
                return FileVisitResult.CONTINUE
            }
        })

        return results
    }

    private fun validateAndResolvePath(path: String, rootPath: Path): Path {
        // 标准化路径
        var normalizedPath = path
        if (!normalizedPath.startsWith("/")) {
            normalizedPath = "/$normalizedPath"
        }

        // 检查路径遍历
        if (normalizedPath.contains("..") || normalizedPath.contains("~")) {
            throw IllegalArgumentException("Path traversal not allowed")
        }

        // 转换虚拟路径为文件系统路径
        val relative = normalizedPath.substring(1) // 移除前导/
        val fullPath = rootPath.resolve(relative).normalize()

        // 确保路径在根目录内
        if (!fullPath.startsWith(rootPath)) {
            throw IllegalArgumentException("Path outside root directory: $path")
        }

        return fullPath
    }

    private fun isValidIncludePattern(pattern: String): Boolean {
        if (pattern.isNullOrEmpty()) {
            return false
        }

        // 检查无效字符
        return !pattern.contains('\u0000') && !pattern.contains('\n') && !pattern.contains('\r')
    }

    private fun matchIncludePattern(filename: String, pattern: String): Boolean {
        // 简单的glob匹配 - 将glob转换为regex
        var regex = pattern
            .replace(".", "\\.")
            .replace("*", ".*")
            .replace("?", ".")

        // 处理大括号扩展，如*.{js,ts}
        if (pattern.contains("{") && pattern.contains("}")) {
            regex = regex.replace(Regex("\\{([^}]+)\\}"), "($1)").replace(",", "|")
        }

        return try {
            filename.matches(regex.toRegex())
        } catch (e: Exception) {
            false
        }
    }

    private fun formatResults(results: Map<String, List<MatchInfo>>, outputMode: String, rootPath: Path): String {
        return when (outputMode) {
            "content" -> {
                results.entries.sortedBy { it.key }
                    .flatMap { entry ->
                        entry.value.map { info ->
                            "${entry.key}:${info.lineNumber}:${info.lineText}"
                        }
                    }
                    .joinToString("\n")
            }

            "count" -> {
                results.entries.sortedBy { it.key }
                    .map { entry ->
                        "${entry.key}:${entry.value.size}"
                    }
                    .joinToString("\n")
            }

            else -> {
                results.keys.sorted().joinToString("\n")
            }
        }
    }
}