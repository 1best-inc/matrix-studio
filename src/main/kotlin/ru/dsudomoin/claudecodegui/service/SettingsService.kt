package ru.dsudomoin.claudecodegui.service

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.util.messages.Topic
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import ru.dsudomoin.claudecodegui.ui.compose.input.ModelOption

@Service(Service.Level.APP)
@State(
    name = "ClaudeCodeGuiSettings",
    storages = [Storage("claudeCodeGui.xml")]
)
class SettingsService : PersistentStateComponent<SettingsService.State> {

    data class State(
        /** AI provider: "claude" or "matrix" */
        var providerId: String = "matrix",
        var claudeBaseUrl: String = "https://api.anthropic.com",
        var claudeModel: String = "claude-opus-4-6",
        var maxTokens: Int = 32000,
        var systemPrompt: String = "",
        var nodePath: String = "",
        var claudeExecutablePath: String = "",
        var permissionMode: String = "default",
        var streamingEnabled: Boolean = true,
        var thinkingEnabled: Boolean = true,
        /** Effort level for Claude reasoning: low, medium, high, max */
        var effort: String = "high",
        /** Max budget in USD per query, empty = unlimited */
        var maxBudgetUsd: String = "",
        /** Enable 1M context window beta */
        var betaContext1m: Boolean = false,
        var themePresetId: String = "default",
        var customColorOverrides: Map<String, String> = emptyMap(),
        /** Per-session custom titles: key = "<projectLocationHash>::<sessionId>" */
        var sessionTitleOverrides: Map<String, String> = emptyMap(),
        /** Comma-separated list of tools to explicitly allow (e.g. "Read,Grep") */
        var allowedTools: String = "",
        /** Comma-separated list of tools to disallow (e.g. "Bash,Write") */
        var disallowedTools: String = "",
        /** Continue conversation without explicit prompt continuation marker */
        var continueSession: Boolean = false,
        /** Output format JSON passed to SDK (e.g. {"type":"json","schema":{...}}) */
        var outputFormatJson: String = "",
        /** Enable file checkpointing for rewind support */
        var enableFileCheckpointing: Boolean = false,
        /** MCP servers configuration as JSON: {"name": {"command":"...", "args":[...], "env":{...}}} */
        var mcpServersJson: String = "",
        /** Fallback model when primary model fails */
        var fallbackModel: String = "",
        /** Additional directories Claude can access (comma-separated) */
        var additionalDirectories: String = "",
        /** Custom agents definition as JSON: {"name": {"description":"...", "prompt":"...", "tools":[...]}} */
        var agentsJson: String = "",
        /** Hooks configuration as JSON: {"PreToolUse": [{"matcher":"...", "command":"..."}], ...} */
        var hooksJson: String = "",
        /** Don't persist session to disk */
        var ephemeralSessions: Boolean = false,
        /** Fork session on resume (create branch without modifying original) */
        var forkSessionOnResume: Boolean = false,
        /** Sandbox settings as JSON: {"allowedPaths":[...], "blockedPaths":[...]} */
        var sandboxJson: String = "",
        /** SDK plugins configuration as JSON array: [{"name":"...", "path":"..."}] */
        var pluginsJson: String = "",
        /** Plugin UI language: "" = IDE default, "en" = English, "ru" = Russian */
        var language: String = "",
        /** Font scale factor for chat UI: 1.0 = 100%. Range: 0.7–2.0 */
        var fontScale: Float = 1.0f,

        /** Matrix AI settings */
        var matrixApiKey: String = "",
        var matrixBaseUrl: String = "https://ark.cn-beijing.volces.com/api/v3",
        var matrixModel: String = "doubao-seed-1-8-251228",
        /** Claude API key for @anthropic-ai/claude-agent-sdk */
        var claudeApiKey: String = "",
        
        /** Copilot SDK settings (GitHub Copilot SDK with BYOK) */
        /** BYOK provider type: "openai", "anthropic", "azure", "openai-compatible" */
        var copilotByokProvider: String = "openai",
        /** BYOK API token for the selected provider */
        var copilotByokToken: String = "",
        /** BYOK base URL (optional, for custom endpoints like Ollama, proxy, etc.) */
        var copilotByokBaseUrl: String = "",
        /** Copilot model (e.g., "gpt-4o", "claude-sonnet-4.5") */
        var copilotModel: String = "gpt-4o",
        
        /** Additional AI models configuration as JSON: [{"id": "model1", "name": "Model 1", "apiKey": "...", "baseUrl": "...", "model": "..."}] */
        var additionalModelsJson: String = "[{\"id\":\"Doubao-Seed\", \"icon\":\"\\uD83E\\uDDE0\", \"name\":\"Doubao-Seed1.8\", \"model\":\"doubao-seed-1-8-251228\", \"apiKey\":\"\", \"baseUrl\": \"https://ark.cn-beijing.volces.com/api/v3\"},{\"id\":\"DeepSeek3.2\", \"icon\":\"\\u26A1\", \"name\":\"deepseek-reasoner\", \"model\":\"deepseek-reasoner\", \"apiKey\":\"\", \"baseUrl\": \"https://api.deepseek.com\"},{\"id\":\"Qwen-Coder\", \"icon\":\"\\u2728\", \"name\":\"qwen-coder\", \"model\":\"qwen3-coder-next\", \"apiKey\":\"\", \"baseUrl\": \"https://dashscope.aliyuncs.com/api/v1\"}]"
    )

    @Serializable
    data class OpenAiModel(
        val id: String,
        val name: String,
        val icon: String?,
        val baseUrl: String,
        val apiKey: String,
        val model: String,
    )

    private var myState = State()
    private var modelMap: Map<String, OpenAiModel> = emptyMap()

    override fun getState(): State = myState

    override fun loadState(state: State) {
        myState = state
        modelMap = try {
            val models: List<OpenAiModel> = Json.decodeFromString(myState.additionalModelsJson)
            models.associateBy { it.id }
        } catch (ex: Exception) {
            emptyMap()
        }
    }

    fun allModels(): List<ModelOption> = modelMap.values.map {
        ModelOption(it.id, it.name, it.name, it.icon)
    }

    fun getAiModel(key: String): OpenAiModel? = modelMap[key]?:modelMap.values.firstOrNull()

    companion object {
        fun getInstance(): SettingsService =
            ApplicationManager.getApplication().getService(SettingsService::class.java)
    }
}

/** Fired when plugin UI language changes. */
fun interface LanguageChangeListener {
    fun onLanguageChanged()

    companion object {
        @JvmField
        val TOPIC = Topic.create("ClaudeCodeGui.LanguageChanged", LanguageChangeListener::class.java)
    }
}
