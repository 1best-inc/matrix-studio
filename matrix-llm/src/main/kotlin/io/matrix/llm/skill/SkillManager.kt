package io.matrix.llm.skill

import dev.langchain4j.service.AiServices
import dev.langchain4j.skills.FileSystemSkillLoader
import dev.langchain4j.skills.Skills
import io.matrix.llm.AIExecutionParams
import io.matrix.llm.AIResourceManager
import io.matrix.llm.BaseResourceManager
import io.matrix.llm.models.StreamEvent
import kotlinx.coroutines.flow.Flow
import lombok.extern.slf4j.Slf4j
import java.nio.file.Path


@Slf4j
class SkillManager private constructor(val skillDirs: List<Path>) :
    BaseResourceManager<SkillResource>() {

    override val resourceType: String = "skill"

    init {
        AIResourceManager.registerManager(this)
        loadResources()
    }

    constructor(vararg skillsDirs: String) : this(skillsDirs.map { Path.of(it) })

    constructor(vararg skillsDirs: Path) : this(skillsDirs.toList())

    override fun loadResources() {
        loadResourceDirs(skillDirs) { dir, skillName ->
            val skillDir = dir.resolve(skillName)
            loadSkillFromDirectory(skillDir, dir)
        }
    }

    private fun loadSkillFromDirectory(skillDir: Path, parentDir: Path) {
        val skillName = skillDir.fileName.toString()
        try {
            val skill = FileSystemSkillLoader.loadSkill(skillDir)
            AIResourceManager.registerResource(SkillResource(skill))
            println("Loaded skill: $skillName from $parentDir")
        } catch (e: Exception) {
            println("Failed to load skill $skillName from $parentDir: ${e.message}")
        }
    }

    override fun execute(resource: SkillResource, params: AIExecutionParams): Flow<StreamEvent> {
        val skills = loadSkills(resource)
        params.systemMessage = skills.formatAvailableSkills()
        val assistantBuilder = AiServices.builder(Assistant::class.java)
            .chatModel(params.chatModel)
            .streamingChatModel(params.streamingChatModel)
            .toolProvider(skills.toolProvider())

        return doExecute(
            resource,
            assistantBuilder,
            params
        )
    }

    private fun loadSkills(resource: SkillResource): Skills {
        val own = resource.getSkill()
        val related = resource.relatedSkills().mapNotNull { id ->
            (AIResourceManager.getResource(id) as? SkillResource)?.getSkill()
        }
        return Skills.from(*(listOfNotNull(own) + related).toTypedArray())
    }
}
