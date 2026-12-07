package io.matrix.llm.agent

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import com.fasterxml.jackson.module.kotlin.kotlinModule
import com.fasterxml.jackson.module.kotlin.readValue
import io.matrix.llm.AIResource
import io.matrix.llm.models.AgenticModel
import java.nio.file.Files
import java.nio.file.Path

data class AgentResource(private val model: AgenticModel) : AIResource {

    override val name: String = model.master.name

    override val type: String = "agent"

    override val description: String? = model.master.description

    override val headers: Map<String, List<String>> = emptyMap()

    fun getConfig(): AgenticModel = model

    override fun processContent(input: String): String = input

    companion object {
        private val yamlMapper by lazy {
            com.fasterxml.jackson.databind.ObjectMapper(YAMLFactory())
                .registerModule(kotlinModule())
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        }

        /** 从YAML文件解析Agent */
        fun parse(dir: Path, fileName: String): AgentResource {
            val file = dir.resolve(fileName)
            val yamlContent = Files.readString(file)
            val agenticModel = yamlMapper.readValue<AgenticModel>(yamlContent)
            return AgentResource(agenticModel)
        }
    }
}
