package io.matrix.llm.plugin

import io.matrix.llm.AIExecutionParams
import io.matrix.llm.AIResourceManager
import io.matrix.llm.BaseResourceManager
import io.matrix.llm.models.StreamEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.zip.ZipFile

class PluginManager private constructor(val pluginDirs: List<Path>) :
    BaseResourceManager<PluginResource>() {

    val resourceDirs: MutableMap<String, Set<String>> = mutableMapOf()

    override val resourceType: String = "plugin"

    init {
        AIResourceManager.registerManager(this)
        loadResources()
    }

    constructor(vararg commandsDirs: String) : this(commandsDirs.map { Path.of(it) })

    constructor(vararg commandsDirs: Path) : this(commandsDirs.toList())

    fun getResourceDirsByType(resourceType: String): List<String> {
        return resourceDirs[resourceType]?.toList() ?: emptyList()
    }

    override fun loadResources() {
        loadResourceDirs(pluginDirs) { dir, fileName ->
            if (fileName.endsWith(".zip")) {
                loadPluginFromFile(dir, fileName)
            }
        }
    }

    override fun loadFilesFromDirectory(dir: Path, fileLoader: (Path, String) -> Unit) {
        Files.newDirectoryStream(dir, "*.zip").forEach { file ->
            if (Files.isRegularFile(file)) {
                fileLoader(dir, file.fileName.toString())
            }
        }
    }

    private fun loadPluginFromFile(dir: Path, fileName: String) {
        try {
            val zipFile = File(dir.toFile(), fileName)
            val pluginName = fileName.removeSuffix(".zip")
            
            val tempDir = Files.createTempDirectory("plugin-$pluginName-")
            val pluginDir = tempDir.resolve(pluginName)
            Files.createDirectories(pluginDir)
            
            ZipFile(zipFile).use { zip ->
                zip.entries().asSequence().forEach { entry ->
                    if (!entry.isDirectory) {
                        val entryPath = pluginDir.resolve(entry.name)
                        Files.createDirectories(entryPath.parent)
                        zip.getInputStream(entry).use { input ->
                            Files.copy(input, entryPath, StandardCopyOption.REPLACE_EXISTING)
                        }
                    }
                }
            }
            
            val commandsDir = pluginDir.resolve("commands")
            val skillsDir = pluginDir.resolve("skills")
            val agentsDir = pluginDir.resolve("agents")
            val graphsDir = pluginDir.resolve("graphs")
            
            val dirsToAdd = mutableMapOf<String, String>()
            
            if (Files.exists(commandsDir) && Files.isDirectory(commandsDir)) {
                dirsToAdd["command"] = commandsDir.toString()
            }
            
            if (Files.exists(skillsDir) && Files.isDirectory(skillsDir)) {
                dirsToAdd["skill"] = skillsDir.toString()
            }
            
            if (Files.exists(agentsDir) && Files.isDirectory(agentsDir)) {
                dirsToAdd["agent"] = agentsDir.toString()
            }
            
            if (Files.exists(graphsDir) && Files.isDirectory(graphsDir)) {
                dirsToAdd["graph"] = graphsDir.toString()
            }
            
            dirsToAdd.forEach { (type, path) ->
                val existingDirs = resourceDirs[type]?.toMutableSet() ?: mutableSetOf()
                existingDirs.add(path)
                resourceDirs[type] = existingDirs
            }
            
            val plugin = PluginResource(pluginName)
            AIResourceManager.registerResource(plugin)
            println("Loaded plugin: $pluginName from $dir -> $pluginDir")
        } catch (e: Exception) {
            println("Failed to load plugin $fileName from $dir: ${e.message}")
            e.printStackTrace()
        }
    }

    override fun execute(plugin: PluginResource, params: AIExecutionParams): Flow<StreamEvent> {
        return flowOf(StreamEvent.Error("插件不支持直接运行"))
    }
}
