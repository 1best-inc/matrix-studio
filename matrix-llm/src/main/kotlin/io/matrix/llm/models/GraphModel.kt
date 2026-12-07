package io.matrix.llm.models

import kotlinx.serialization.Serializable
import javax.script.ScriptEngineManager
import javax.script.SimpleBindings

/**
 * 边模型，支持条件路由
 * @param from 起始节点名称
 * @param to 目标节点名称
 * @param expression 条件表达式（JavaScript），为空表示无条件
 */
@Serializable
data class Edge(
    val from: String,
    val to: String,
    val expression: String = ""
)

@Serializable
data class GraphModel(
    var commandName: String,
    var name: String,
    var instructions: String = "",
    var subAgents: List<SubAgent>,
    var edges: List<Edge>,
    var tools: List<String> = emptyList(),
    var slashCommand: Boolean = false
) {
    companion object {
        private val scriptEngine = ScriptEngineManager().getEngineByName("JavaScript")

        /**
         * 执行条件表达式
         * @param condition 条件表达式
         * @param context 上下文变量
         * @return 是否满足条件
         */
        fun evaluate(expression: String, state: Map<String, Any>): Any? {
            if (expression.isBlank()) return null
            val bindings = SimpleBindings()
            // 把所有 state 中的键作为变量注入
            state.forEach { (key, value) -> bindings[key] = value }
            return scriptEngine.eval(expression, bindings)
        }
    }
}
