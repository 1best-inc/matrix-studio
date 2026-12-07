package io.matrix.llm.models

import kotlinx.serialization.Serializable

enum class MasterMode { SUPERVISOR, PLANNER, SEQUENTIAL, PARALLEL, CONDITIONAL, LOOP }

@Serializable
data class InputArgument(
    val name: String,
    val type: String = "String"
)

@Serializable
data class WorkerConfig(
    val name: String,
    val description: String,
    val commandName: String? = null,
    val skillNames: List<String> = emptyList(),
    val inlineCommand: String? = null,
    val allowedTools: List<String> = emptyList(),
    val outputKey: String? = null,
    val maxTokens: Int = 2048,
    val userMessage: String? = null,
    val arguments: List<InputArgument> = emptyList(),
) {
    init {
        val hasCommand = !commandName.isNullOrBlank() || !inlineCommand.isNullOrBlank()
        require(skillNames.isNotEmpty() || hasCommand) { "skillNames, commandName, or inlineCommand must be provided" }
    }

    fun isSkillBased(): Boolean = skillNames.isNotEmpty()

    fun isInlineCommandBased(): Boolean = !inlineCommand.isNullOrBlank()
}

@Serializable
data class MasterConfig(
    val name: String,
    val description: String,
    val mode: MasterMode,
    val instructions: String,
    val subAgentKeys: List<String>,
    val maxInvocations: Int = 10,
    val responseStrategy: String = "SUMMARY",
    val contextStrategy: String = "FULL",
)

@Serializable
data class AgenticModel(
    val master: MasterConfig,
    val workers: List<WorkerConfig>
) {
    val mode: MasterMode get() = master.mode
}