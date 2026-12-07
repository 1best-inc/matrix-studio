package io.matrix.llm

import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import java.nio.file.*
import java.nio.file.StandardWatchEventKinds.*

/**
 * 文件监听管理器，用于监听目录变化并触发资源重载
 */
class AIResourceWatcher(private val scope: CoroutineScope) {
    
    private val watchService: WatchService = FileSystems.getDefault().newWatchService()
    private val watchedPaths: MutableMap<Path, WatchedResource> = mutableMapOf()
    private val eventChannel = Channel<WatchEvent<*>>()
    private var isRunning = false
    private var watcherJob: Job? = null

    /**
     * 被监听的资源信息
     */
    data class WatchedResource(
        val path: Path,
        val resourceType: String,
        val manager: AIResourceManager<*>
    )

    /**
     * 开始监听目录变化
     */
    fun start() {
        if (isRunning) return
        isRunning = true
        
        watcherJob = scope.launch(Dispatchers.IO) {
            try {
                while (isActive && isRunning) {
                    val watchKey = watchService.take() ?: continue
                    
                    val events = watchKey.pollEvents()
                    for (event in events) {
                        val eventKind = event.kind()
                        if (eventKind == OVERFLOW) continue
                        
                        val eventPath = watchKey.watchable() as? Path ?: continue
                        val relativePath = event.context() as? Path ?: continue
                        val fullPath = eventPath.resolve(relativePath)
                        
                        watchedPaths.values.firstOrNull { it.path == eventPath }?.let { watched ->
                            handleEvent(eventKind, fullPath, watched)
                        }
                    }
                    
                    watchKey.reset()
                }
            } catch (e: Exception) {
                if (e is InterruptedException) {
                    println("WatcherManager interrupted")
                } else {
                    println("WatcherManager error: ${e.message}")
                }
            } finally {
                watchService.close()
            }
        }
    }

    /**
     * 监听指定路径
     */
    fun watchPath(path: Path, resourceType: String, manager: AIResourceManager<*>) {
        try {
            if (!Files.exists(path)) {
                println("Path does not exist, cannot watch: $path")
                return
            }
            
            val watched = WatchedResource(path, resourceType, manager)
            watchedPaths[path] = watched
            
            path.register(
                watchService,
                ENTRY_CREATE,
                ENTRY_DELETE,
                ENTRY_MODIFY
            )
            
            println("Started watching $resourceType directory: $path")
        } catch (e: Exception) {
            println("Failed to watch path $path: ${e.message}")
        }
    }

    /**
     * 处理文件变化事件
     */
    private fun handleEvent(eventKind: WatchEvent.Kind<*>, path: Path, watched: WatchedResource) {
        scope.launch(Dispatchers.IO) {
            when (eventKind) {
                ENTRY_CREATE -> {
                    println("File created: $path")
                    watched.manager.reload(watched.path)
                }
                ENTRY_DELETE -> {
                    println("File deleted: $path")
                    watched.manager.reload(watched.path)
                }
                ENTRY_MODIFY -> {
                    // 添加防抖处理，避免连续触发
                    delay(200)
                    println("File modified: $path")
                    watched.manager.reload(watched.path)
                }
            }
        }
    }

    /**
     * 停止监听并优雅关闭
     */
    fun shutdown() {
        isRunning = false
        watcherJob?.cancel()
        
        watchedPaths.clear()
        eventChannel.close()
        
        println("WatcherManager shut down gracefully")
    }
}
