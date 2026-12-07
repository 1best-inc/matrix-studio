package io.matrix.llm.tools

import io.matrix.llm.models.StreamEvent
import io.matrix.llm.util.ExtensionUtil
import java.util.function.Predicate

/**
 * 矩阵工具接口，所有工具类都应该实现此接口
 * 用于扩展点工具的统一管理和使用
 */
abstract class ToolCommand<in ToolParams, out ToolReturn>(
    open val name: String,
    open val tags: List<String> = listOf()
) {
    /**
     * 执行前置动作
     */
    open fun preExecute(): List<StreamEvent> = emptyList()

    /**
     * 执行工具命令
     * 
     * @param params 工具命令参数
     * @return 工具命令执行结果
     */
    abstract fun execute(params: ToolParams): ToolReturn

    /**
     * 执行后置动作
     */
    open fun postExecute() {}

    companion object {

        /**
         * 创建一个根据工具名称过滤的 Predicate
         * @param names 要匹配的工具名称列表
         * @return 过滤工具的 Predicate
         */
        @JvmStatic
        fun hasName(vararg names: String): Predicate<ToolCommand<*, *>> {
            return Predicate { tool ->
                names.any { it.equals(tool.name, ignoreCase = true) }
            }
        }

        /**
         * 获取所有 MatrixTool 实例
         * @return 所有 MatrixTool 实例列表
         */
        @JvmStatic
        fun getAll(): List<ToolCommand<*, *>> {
            return ExtensionUtil.loadAll(ToolCommand::class.java)
        }

        /**
         * 根据 Predicate 获取 MatrixTool 实例
         * @param filter 过滤条件
         * @return 符合条件的 MatrixTool 实例列表
         */
        @JvmStatic
        fun getByFilter(classLoader: ClassLoader, filter: Predicate<ToolCommand<*, *>>): List<ToolCommand<*, *>> {
            return ExtensionUtil.loadAll(classLoader, ToolCommand::class.java, filter)
        }

        /**
         * 根据名称获取 MatrixTool 实例
         * @param names 名称列表
         * @return 名称匹配的 MatrixTool 实例列表
         */
        @JvmStatic
        fun getByName(classLoader: ClassLoader, vararg names: String): List<ToolCommand<*, *>> {
            return getByFilter(classLoader, hasName(*names))
        }
    }
}

/**
 * 工具命令参数
 */
open class ToolParams

/**
 * 工具命令执行结果
 */
open class ToolReturn