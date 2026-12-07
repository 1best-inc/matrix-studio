package io.matrix.llm.graph

import io.matrix.llm.AIResource

/**
 * 深度代理资源包装类，让DeepAgent实现AIResource接口
 */
class GraphResource(private val agent: DeepAgent) : AIResource {
    override val name: String
        get() = agent.name

    override val type: String = "graph"

    fun getAgent(): DeepAgent {
        return agent
    }

    override val description: String? = name
}
