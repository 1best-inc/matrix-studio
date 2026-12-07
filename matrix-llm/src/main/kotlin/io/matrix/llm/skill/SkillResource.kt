package io.matrix.llm.skill

import dev.langchain4j.skills.FileSystemSkill
import io.matrix.llm.AIResource

/**
 * 技能资源包装类，让FileSystemSkill实现AIResource接口
 */
class SkillResource(private val skill: FileSystemSkill) : AIResource {

    override val type: String = "skill"

    override val name: String
        get() = skill.name()

    override val description: String? = skill.name()

    override val headers: Map<String, List<String>> = skill.headers()

    override val asSlashCommand: Boolean = getHeader("slash_command").toBoolean()

    fun getSkill(): FileSystemSkill {
        return skill
    }

    fun relatedSkills(): List<String> = getHeader("related_skills")
        ?.split(",")
        ?.map { it.trim() }
        ?: emptyList()

    override fun processContent(input: String): String {
        return "activate_skill(${name}) $input"
    }
}
