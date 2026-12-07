package io.matrix.llm.graph

import dev.langchain4j.model.chat.StreamingChatModel
import io.matrix.llm.AIExecutionParams
import io.matrix.llm.AIResourceManager
import io.matrix.llm.models.GraphModel
import io.matrix.llm.models.State
import io.matrix.llm.models.StreamEvent
import io.matrix.llm.models.SubAgent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.runBlocking
import org.bsc.langgraph4j.StateGraph
import org.bsc.langgraph4j.action.AsyncEdgeAction
import org.bsc.langgraph4j.action.AsyncNodeActionWithConfig
import org.bsc.langgraph4j.action.AsyncNodeActionWithConfig.node_async
import org.bsc.langgraph4j.action.NodeActionWithConfig

data class DeepAgent(
    val graphModel: GraphModel,
    var stateGraph: StateGraph<State>? = null,
) {
    val name: String
        get() = graphModel.commandName

    fun buildGraph(): StateGraph<State> {
        if (stateGraph != null) {
            return stateGraph!!
        }
        require(graphModel!!.subAgents.isNotEmpty()) { "subAgents cannot be empty" }
        require(graphModel!!.edges.isNotEmpty()) { "edges cannot be empty" }

        val graph = StateGraph(State.serializer())
        graphModel!!.subAgents.forEach { agent ->
            graph.addNode(agent.name, makeNode(agent))
        }

        graphModel!!.edges.forEach { edge ->
            if (edge.expression.isBlank()) {
                // 无条件边
                graph.addEdge(edge.from, edge.to)
            } else {
                // 条件边
                graph.addConditionalEdges(
                    edge.from,
                    AsyncEdgeAction.edge_async {
                        // 评估 JS 表达式
                        // 约定：条件表达式返回 true/false 时，true 走向 to，false 留在当前（或走向其他）
                        when (val result = GraphModel.evaluate(edge.expression, it.data())) {
                            true -> edge.to
                            false -> null  // 或返回一个默认停留节点
                            is String -> result  // 如果表达式直接返回路由字符串
                            else -> edge.to // 默认
                        }
                    },
                    mapOf(
                        edge.to to edge.to
                    )
                )
            }
        }

        this.stateGraph = graph
        return graph
    }

    private fun makeNode(subAgent: SubAgent): AsyncNodeActionWithConfig<State> {
        val node = NodeActionWithConfig<State> { state, config ->
            val skill = subAgent.resourceName
            val arguments = state.value<String>(subAgent.inputKey).orElse("")
            val eventChannel = config.metadata("eventChannel").get() as Channel<StreamEvent>
//            val chatModel = config.metadata("chatModel").get() as? ChatModel
            val streamingChatModel = config.metadata("streamingChatModel").get() as? StreamingChatModel
            var finalResult = ""
            // 使用 runBlocking 等待执行完成
            runBlocking {
                AIResourceManager.execute(AIExecutionParams(skill, arguments, null, streamingChatModel))
                    .collect { event ->
                        eventChannel?.send(event)
                        if (event is StreamEvent.SkillEnd) {
                            finalResult = event.result ?: ""
                        }
                    }
            }
            mapOf(subAgent.outputKey to finalResult)
        }
        return node_async(node)
    }
}
