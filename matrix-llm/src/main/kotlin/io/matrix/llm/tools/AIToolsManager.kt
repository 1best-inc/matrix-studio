package io.matrix.llm.tools

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import java.util.concurrent.ConcurrentHashMap

object AIToolManager {
    val deferredMap: MutableMap<String, CompletableDeferred<Map<String, Any>>> = ConcurrentHashMap()

    /** 全局变量缓存，用于在 ToolCommand 之间共享数据 */
    private val variables: MutableMap<String, Any> = ConcurrentHashMap()

    fun createDeferred(callId: String) {
        deferredMap[callId] = CompletableDeferred()
    }

    fun awaitAndRemove(callId: String): Map<String, Any> {
        return runBlocking {
            val deferred = deferredMap[callId]
                ?: throw IllegalStateException("No pending question for callId $callId")
            deferred.await().also {
                deferredMap.remove(callId)
            }
        }
    }

    fun provideAnswer(callId: String, answer: JsonObject) {
        deferredMap[callId]?.complete(answer)
    }

    fun cancel(callId: String) {
        deferredMap.remove(callId)?.cancel()
    }

    /**
     * 设置全局变量
     * @param key 变量名
     * @param value 变量值
     */
    fun setVariable(key: String, value: Any) {
        variables[key] = value
    }

    /**
     * 获取全局变量（带默认值）
     * @param key 变量名
     * @param defaultValue 默认值
     * @return 变量值，如果不存在返回默认值
     */
    fun <T> getVariable(key: String, defaultValue: T): T {
        @Suppress("UNCHECKED_CAST")
        return variables.getOrDefault(key, defaultValue) as T
    }

    /**
     * 删除全局变量
     * @param key 变量名
     * @return 被删除的变量值，如果不存在返回 null
     */
    fun removeVariable(key: String): Any? {
        return variables.remove(key)
    }

    /**
     * 获取所有变量的副本
     * @return 变量的不可变副本
     */
    fun getVariables(): Map<String, Any> {
        return HashMap(variables)
    }

    /**
     * 清除所有变量
     */
    fun clearVariables() {
        variables.clear()
    }

    /**
     * 获取变量数量
     * @return 变量数量
     */
    fun getVariableCount(): Int {
        return variables.size
    }
}

