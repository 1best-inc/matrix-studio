package io.matrix.llm.models

data class SkillModel(
    var skillName: String,
    var name: String,
    var description: String = "",
    var content: String = "",
    val frontmatter: Map<String, List<String>> = emptyMap(),
)