package io.matrix.llm.command

import dev.langchain4j.service.AiServices
import io.matrix.llm.AIExecutionParams
import io.matrix.llm.AIResourceManager
import io.matrix.llm.BaseResourceManager
import io.matrix.llm.models.StreamEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import java.nio.file.Files
import java.nio.file.Path

/**
 * 命令管理器，用于加载和执行基于Markdown的命令
 * 参考Claude Code Commands的设计，命令文件为Markdown格式，存放在.claude/commands/目录下
 */
class CommandManager private constructor(val commandDirs: List<Path>) :
    BaseResourceManager<CommandResource>() {

    override val resourceType: String = "command"

    init {
        AIResourceManager.registerManager(this)
        loadResources()
    }

    constructor(vararg commandsDirs: String) : this(commandsDirs.map { Path.of(it) })

    constructor(vararg commandsDirs: Path) : this(commandsDirs.toList())

    override fun loadResources() {
        loadResourceDirs(commandDirs) { dir, fileName ->
            if (fileName.endsWith(".md")) {
                loadCommandFromFile(dir, fileName)
            }
        }
    }

    override fun loadFilesFromDirectory(dir: Path, fileLoader: (Path, String) -> Unit) {
        Files.newDirectoryStream(dir, "*.md").forEach { file ->
            if (Files.isRegularFile(file)) {
                fileLoader(dir, file.fileName.toString())
            }
        }
    }

    private fun loadCommandFromFile(dir: Path, fileName: String) {
        try {
            val command = CommandResource.parse(dir, fileName)
            AIResourceManager.registerResource(command)
            println("Loaded command: ${command.name} from $dir")
        } catch (e: Exception) {
            println("Failed to load command $fileName from $dir: ${e.message}")
        }
    }

    override fun execute(command: CommandResource, params: AIExecutionParams): Flow<StreamEvent> {
        if (command == null) {
            return channelFlow {
                send(StreamEvent.Error("Command: '${params.resourceName}' not found.", "CommandNotFound"))
            }
        }
        params.systemMessage = command.content
        val assistantBuilder = AiServices.builder(Assistant::class.java)
            .chatModel(params.chatModel)
            .streamingChatModel(params.streamingChatModel)
        return doExecute(command, assistantBuilder, params)
    }
}
