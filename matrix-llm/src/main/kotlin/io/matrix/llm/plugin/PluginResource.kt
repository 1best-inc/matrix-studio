package io.matrix.llm.plugin

import io.matrix.llm.AIResource
import java.nio.file.Path

/**
 * 命令类，表示一个基于Markdown的命令
 */
data class PluginResource(
    override val name: String,
) : AIResource {

    override val type: String = "plugin"

    override val description: String? = name

    override val asSlashCommand = false

    companion object {
        /**
         * 从Markdown内容解析命令
         */
        fun parse(dir: Path, file: String): PluginResource {
            return PluginResource(file)
        }
    }
}