package io.matrix.llm.command

import dev.langchain4j.skills.FileSystemSkillLoader
import io.matrix.llm.AIResource
import java.nio.file.Path

/**
 * 命令类，表示一个基于Markdown的命令
 */
data class CommandResource(
    override val name: String,
    val content: String,
    val frontmatter: Map<String, List<String>> = emptyMap()
) : AIResource {

    override val type: String = "command"

    override val description: String? = name

    override val headers: Map<String, List<String>> = frontmatter

    override val asSlashCommand: Boolean = getHeader("slash_command").toBoolean()

    /**
     * 处理命令内容，替换参数
     */
    override fun processContent(input: String): String {
        return input
    }

    companion object {
        /**
         * 从Markdown内容解析命令
         */
        fun parse(dir: Path, file: String): CommandResource {
            val skill = FileSystemSkillLoader.loadSkill(dir, file)
            return CommandResource(skill.name(), skill.content(), skill.headers())
        }
    }
}