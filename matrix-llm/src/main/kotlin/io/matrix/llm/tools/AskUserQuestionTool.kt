package io.matrix.llm.tools

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory

// 问题选项类
@Serializable
data class QuestionOption(
    @P("The label for the option, displayed to the user")
    val label: String,
    @P("A description of what this option means or what will happen if chosen")
    val description: String,
)

// 问题类
@Serializable
data class Question(
    @P("The question text to ask the user")
    val question: String,
    @P("A short header for the question, displayed as a chip/tag")
    val header: String,
    @P("A list of options for the user to choose from")
    val options: List<QuestionOption>,
    @P("Whether multiple options can be selected (default: false)")
    val multiSelect: Boolean = false
)

// 工具参数类
@Serializable
data class AskUserQuestionParams(
    @P("A list of questions to ask the user")
    val questions: List<Question>,
    @P("Optional metadata for the questions")
    val metadata: Map<String, String>? = null
) : ToolParams()

// 工具执行结果类
data class AskUserQuestionResult(
    @P("The list of questions that were asked")
    val questions: List<Question>,
    @P("The map of answers provided by the user")
    val answers: Map<String, Any>,
) : ToolReturn()

class AskUserQuestionTool : ToolCommand<AskUserQuestionParams, AskUserQuestionResult>("ask_user_question") {
    private val log = LoggerFactory.getLogger(AskUserQuestionTool::class.java)

    // 向用户提问的工具方法
    @Tool(
        name = "ask_user_question",
        value = ["Ask the user one or more multiple-choice questions. Supports single and multiple selection."]
    )
    override fun execute(params: AskUserQuestionParams): AskUserQuestionResult {
        val questions = params.questions
        val result = AIToolManager.awaitAndRemove("ask_user_question")

        return AskUserQuestionResult(
            questions,
            result
        )
    }
}
