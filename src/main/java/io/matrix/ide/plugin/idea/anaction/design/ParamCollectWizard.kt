package io.matrix.ide.plugin.idea.anaction.design

import com.intellij.ide.wizard.setMinimumWidthForAllRowLabels
import com.intellij.ide.wizard.withVisualPadding
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.validation.CHECK_NON_EMPTY
import com.intellij.ui.dsl.builder.*
import com.intellij.util.ui.JBUI
import javax.swing.JComponent

/**
 * 参数收集向导
 * 用于从用户收集动态参数
 */
class ParamCollectWizard @JvmOverloads constructor(
    private val project: Project,
    private val title: String,
    private val params: List<String>,
    private val values: Map<String, Any> = emptyMap()
) {
    companion object {
        private const val DIALOG_WIDTH = 500
        private const val BASE_HEIGHT = 100
        private const val HEIGHT_PER_PARAM = 40
        private const val LABEL_MIN_WIDTH = 75
        private const val TEXT_FIELD_COLUMNS = 30
        private const val INT_FIELD_COLUMNS = 15
        private const val SELECT_FIELD_COLUMNS = 30
        private const val MAX_PARAMS = 15
    }

    private val paramValues = mutableMapOf<String, Any?>()
    private val actionParams = parseParams(params)

    fun paramSchemas(): List<ParamSchema> = actionParams;

    /**
     * 显示参数收集对话框并返回收集的参数
     * @return 收集的参数映射，如果用户取消则返回null
     */
    fun collectParams(): Map<String, Any>? {
        if (actionParams.isEmpty()) {
            return emptyMap()
        }

        val dialog = CollectDialog(project, title, actionParams, paramValues)
        return if (dialog.showAndGet()) {
            dialog.getCollectedParams()
        } else {
            null
        }
    }

    /**
     * 动作参数定义
     */
    data class ParamSchema(
        val name: String,
        val type: String,
        val label: String,
        val description: String = "",
        val defaultValue: String = ""
    )

    /**
     * 解析参数字符串列表
     * 每个参数格式: name:type:label:description:defaultValue
     * @param paramsList 参数字符串列表
     * @return 参数对象列表
     */
    private fun parseParams(paramsList: List<String>): List<ParamSchema> {
        if (paramsList.size > MAX_PARAMS) {
            throw IllegalArgumentException("参数个数超过限制，最多支持 $MAX_PARAMS 个参数")
        }

        val result = mutableListOf<ParamSchema>()
        for (paramDef in paramsList) {
            val parts = paramDef.trim().split(":")
            if (parts.size >= 2) {
                val name = parts[0].trim()
                val type = parts[1].trim()
                val label = if (parts.size > 2) parts[2].trim() else name
                val description = if (parts.size > 3) parts[3].trim() else ""
                var defaultValue = if (parts.size > 4) parts[4].trim() else ""
                if (values.containsKey(name)) {
                    defaultValue = values[name] as? String ?: ""
                }
                result.add(ParamSchema(name, type, label, description, defaultValue))
            }
        }

        return result
    }

    /**
     * 参数处理器接口
     */
    private interface ParamHandler<T> {
        fun getDefaultValue(defaultStr: String): T
        fun setupField(panel: Panel, param: ParamSchema, paramValues: MutableMap<String, Any?>)
        fun getValue(value: Any?): T
    }

    private object StringParamHandler : ParamHandler<String> {
        override fun getDefaultValue(defaultStr: String): String = defaultStr

        override fun setupField(panel: Panel, param: ParamSchema, paramValues: MutableMap<String, Any?>) {
            panel.row(param.label + ":") {
                textField()
                    .columns(TEXT_FIELD_COLUMNS)  // 使用常量设置列数
                    .comment(param.description)
                    .trimmedTextValidation(CHECK_NON_EMPTY)
                    .bindText({ getValue(paramValues[param.name]) })
                    { paramValues[param.name] = it }
            }
        }

        override fun getValue(value: Any?): String = value as? String ?: ""
    }

    private object BooleanParamHandler : ParamHandler<Boolean> {
        override fun getDefaultValue(defaultStr: String): Boolean = defaultStr.toBoolean()

        override fun setupField(panel: Panel, param: ParamSchema, paramValues: MutableMap<String, Any?>) {
            panel.row("") {
                checkBox(param.label)
                    .comment(param.description)
                    .bindSelected({ getValue(paramValues[param.name]) })
                    { paramValues[param.name] = it }
            }
        }

        override fun getValue(value: Any?): Boolean = value as? Boolean ?: false
    }

    private object IntParamHandler : ParamHandler<Int> {
        override fun getDefaultValue(defaultStr: String): Int = defaultStr.toIntOrNull() ?: 0

        override fun setupField(panel: Panel, param: ParamSchema, paramValues: MutableMap<String, Any?>) {
            panel.row(param.label + ":") {
                intTextField()
                    .columns(INT_FIELD_COLUMNS)  // 使用常量设置列数
                    .comment(param.description)
                    .bindText({ getValue(paramValues[param.name]).toString() })
                    { paramValues[param.name] = it.toIntOrNull() ?: 0 }
            }
        }

        override fun getValue(value: Any?): Int = value as? Int ?: 0
    }

    private object SelectParamHandler : ParamHandler<String> {
        override fun getDefaultValue(defaultStr: String): String {
            val options = defaultStr.split(",").map { it.trim() }
            return options.firstOrNull() ?: ""
        }

        override fun setupField(panel: Panel, param: ParamSchema, paramValues: MutableMap<String, Any?>) {
            val options = param.defaultValue.split(",").map { it.trim() }
            panel.row(param.label + ":") {
                comboBox(options)
                    .columns(SELECT_FIELD_COLUMNS)
                    .comment(param.description)
                    .bindItem({ getValue(paramValues[param.name]) })
                    { paramValues[param.name] = it }
            }
        }

        override fun getValue(value: Any?): String = value as? String ?: ""
    }

    private class CollectDialog(
        project: Project,
        title: String,
        private val params: List<ParamSchema>,
        private val paramValues: MutableMap<String, Any?>
    ) : DialogWrapper(project) {
        init {
            setTitle(title)
            init()
            setSize(DIALOG_WIDTH, BASE_HEIGHT + params.size * HEIGHT_PER_PARAM)
        }

        override fun createCenterPanel(): JComponent = panel {
            for (param in params) {
                val handler = getParamHandler(param.type)
                if (!paramValues.containsKey(param.name)) {
                    paramValues[param.name] = handler.getDefaultValue(param.defaultValue)
                }
                handler.setupField(this@panel, param, paramValues)
            }
        }.withVisualPadding(topField = false)
            .apply {
                setMinimumWidthForAllRowLabels(JBUI.scale(LABEL_MIN_WIDTH))
            }

        private fun getParamHandler(type: String): ParamHandler<*> {
            return when (type.lowercase()) {
                "boolean" -> BooleanParamHandler
                "int", "integer" -> IntParamHandler
                "select" -> SelectParamHandler
                else -> StringParamHandler
            }
        }

        fun getCollectedParams(): Map<String, Any> {
            val result = HashMap<String, Any>()
            for ((key, value) in paramValues) {
                if (value != null) {
                    result[key] = value
                }
            }
            return result
        }
    }
}